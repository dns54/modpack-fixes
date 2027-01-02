package com.dns54.modpackfixes;

import java.io.IOException;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.SeekableByteChannel;
import java.nio.file.DirectoryStream;
import java.nio.file.FileSystem;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.spi.FileSystemProvider;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import net.neoforged.fml.loading.FMLPaths;
import sun.misc.Unsafe;

/**
 * NeoForge opens every jar nested inside a mod through the JDK's zip file system, which reads a zip
 * inside a zip fully into a {@code byte[]}. It opens each one about three times, including the ones it
 * then doesn't use, and never lets go of them. Once the game has loaded, this writes each distinct
 * jar once to a file, maps that file, and points the open zip file systems at it.
 *
 * <p>Nothing is changed until the file is written, mapped and verified. Any failure before that leaves
 * NeoForge's copies in place.
 */
final class NestedJarMemory {
    private static final String FILE_PREFIX = "nested-jars-";
    private static final int CHUNK = 1 << 20;

    private record Slice(long offset, int size) {}

    /** One open zip file system that holds its jar in memory. */
    private record OpenJar(FileSystem zip, SeekableByteChannel channel, Map<Path, Object> unionEntries, Path unionKey) {}

    private final Unsafe unsafe;
    private final MethodHandles.Lookup lookup;
    private final Class<?> zipClass;
    private final Class<?> memoryChannelClass;
    private final long zipChannelOffset;

    private NestedJarMemory() throws ReflectiveOperationException {
        Field unsafeField = Unsafe.class.getDeclaredField("theUnsafe");
        unsafeField.setAccessible(true);
        this.unsafe = (Unsafe) unsafeField.get(null);
        // UnionFileSystem gets at the same zip internals through this same field.
        Field lookupField = MethodHandles.Lookup.class.getDeclaredField("IMPL_LOOKUP");
        this.lookup = (MethodHandles.Lookup) this.unsafe.getObject(
                this.unsafe.staticFieldBase(lookupField), this.unsafe.staticFieldOffset(lookupField));
        this.zipClass = Class.forName("jdk.nio.zipfs.ZipFileSystem");
        this.memoryChannelClass = Class.forName("jdk.nio.zipfs.ByteArrayChannel");
        this.zipChannelOffset = this.unsafe.objectFieldOffset(this.zipClass.getDeclaredField("ch"));
    }

    static void moveToDiskInBackground() {
        Thread thread = new Thread(() -> {
            try {
                new NestedJarMemory().run();
            } catch (Throwable t) {
                ModpackFixes.LOGGER.warn("Could not move nested jars out of memory, leaving them as they are", t);
            }
        }, "Modpack Fixes nested jars");
        thread.setDaemon(true);
        thread.setPriority(Thread.MIN_PRIORITY);
        thread.start();
    }

    private void run() throws Throwable {
        List<OpenJar> jars = this.findOpenJars();
        if (jars.isEmpty()) {
            return;
        }
        Path directory = FMLPaths.GAMEDIR.get().resolve(".cache").resolve(ModpackFixes.MOD_ID);
        Files.createDirectories(directory);
        deleteOldFiles(directory);
        Path file = directory.resolve(FILE_PREFIX + ProcessHandle.current().pid() + ".bin");

        List<Slice> slices = new ArrayList<>(jars.size());
        ByteBuffer mapped;
        long inMemory = 0;
        try {
            Map<String, Slice> written = new HashMap<>();
            try (FileChannel out = FileChannel.open(file,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.READ, StandardOpenOption.WRITE)) {
                long end = 0;
                for (OpenJar jar : jars) {
                    MessageDigest digest = MessageDigest.getInstance("SHA-256");
                    int size = copy(jar.channel(), out, end, digest);
                    inMemory += size;
                    String hash = HexFormat.of().formatHex(digest.digest());
                    Slice known = written.get(hash);
                    if (known == null) {
                        known = new Slice(end, size);
                        written.put(hash, known);
                        end += size;
                    }
                    slices.add(known);
                }
                mapped = out.map(FileChannel.MapMode.READ_ONLY, 0, end);
            }
            verify(mapped, written);
        } finally {
            // The mapping outlives the file's name, except on Windows, where the next start cleans up.
            try {
                Files.deleteIfExists(file);
            } catch (IOException e) {
                file.toFile().deleteOnExit();
            }
        }

        for (int i = 0; i < jars.size(); i++) {
            Slice slice = slices.get(i);
            this.swap(jars.get(i), new MappedJarChannel(mapped.slice((int) slice.offset(), slice.size())));
        }
        ModpackFixes.LOGGER.info("Moved {} copies of nested jars ({} MB) out of memory into a {} MB file",
                jars.size(), inMemory >> 20, mapped.capacity() >> 20);
    }

    private List<OpenJar> findOpenJars() throws Throwable {
        List<OpenJar> jars = new ArrayList<>();
        for (FileSystemProvider provider : FileSystemProvider.installedProviders()) {
            if (provider.getScheme().equals("union")) {
                for (Object union : this.openFileSystems(provider)) {
                    @SuppressWarnings("unchecked")
                    Map<Path, Object> entries = (Map<Path, Object>) this.get(union, "embeddedFileSystems");
                    for (Map.Entry<Path, Object> entry : entries.entrySet()) {
                        this.addIfInMemory(jars, this.get(entry.getValue(), "fs"), entries, entry.getKey());
                    }
                }
            } else if (provider.getScheme().equals("jij")) {
                for (Object nested : this.openFileSystems(provider)) {
                    this.addIfInMemory(jars, this.get(this.get(nested, "innerSystem"), "value"), null, null);
                }
            }
        }
        return jars;
    }

    private void addIfInMemory(List<OpenJar> jars, Object zip, Map<Path, Object> unionEntries, Path unionKey) {
        if (zip != null && zip.getClass() == this.zipClass && ((FileSystem) zip).isOpen()) {
            Object channel = this.unsafe.getObjectVolatile(zip, this.zipChannelOffset);
            if (this.memoryChannelClass.isInstance(channel)) {
                jars.add(new OpenJar((FileSystem) zip, (SeekableByteChannel) channel, unionEntries, unionKey));
            }
        }
    }

    private List<Object> openFileSystems(FileSystemProvider provider) throws Throwable {
        Map<?, ?> fileSystems = (Map<?, ?>) this.get(provider, "fileSystems");
        synchronized (fileSystems) {
            return new ArrayList<>(fileSystems.values());
        }
    }

    private Object get(Object owner, String name) throws Throwable {
        for (Class<?> type = owner.getClass(); type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (field.getName().equals(name)) {
                    return this.lookup.unreflectGetter(field).invoke(owner);
                }
            }
        }
        throw new NoSuchFieldException(owner.getClass().getName() + "." + name);
    }

    /** UnionFileSystem keeps the channel in a record next to the zip, so that needs replacing too. */
    private void swap(OpenJar jar, MappedJarChannel channel) throws Throwable {
        if (jar.unionEntries() != null) {
            Object old = jar.unionEntries().get(jar.unionKey());
            MethodHandle constructor = this.lookup.findConstructor(old.getClass(),
                    MethodType.methodType(void.class, Path.class, FileSystem.class, SeekableByteChannel.class));
            Object replacement = constructor.invoke(jar.unionKey(), jar.zip(), (SeekableByteChannel) channel);
            jar.unionEntries().replace(jar.unionKey(), replacement);
        }
        this.unsafe.putObjectVolatile(jar.zip(), this.zipChannelOffset, channel);
    }

    private static int copy(SeekableByteChannel in, FileChannel out, long end, MessageDigest digest) throws IOException {
        ByteBuffer buffer = ByteBuffer.allocate(CHUNK);
        int size = Math.toIntExact(in.size());
        int done = 0;
        while (done < size) {
            buffer.clear();
            // The zip file system also locks the channel around each seek and read.
            synchronized (in) {
                if (in.position(done).read(buffer) < 0) {
                    throw new IOException("Nested jar ended early");
                }
            }
            buffer.flip();
            digest.update(buffer.duplicate());
            long to = end + done;
            done += buffer.remaining();
            while (buffer.hasRemaining()) {
                to += out.write(buffer, to);
            }
        }
        return size;
    }

    private static void verify(ByteBuffer mapped, Map<String, Slice> written) throws IOException, GeneralSecurityException {
        for (Map.Entry<String, Slice> entry : written.entrySet()) {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(mapped.slice((int) entry.getValue().offset(), entry.getValue().size()));
            if (!HexFormat.of().formatHex(digest.digest()).equals(entry.getKey())) {
                throw new IOException("Nested jar was not written correctly");
            }
        }
    }

    private static void deleteOldFiles(Path directory) throws IOException {
        try (DirectoryStream<Path> files = Files.newDirectoryStream(directory, FILE_PREFIX + "*.bin")) {
            for (Path file : files) {
                try {
                    Files.deleteIfExists(file);
                } catch (IOException ignored) {
                    // Still in use by another running instance on Windows.
                }
            }
        }
    }
}

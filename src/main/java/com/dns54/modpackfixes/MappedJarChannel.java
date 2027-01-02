package com.dns54.modpackfixes;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.NonWritableChannelException;
import java.nio.channels.ReadableByteChannel;
import java.nio.channels.WritableByteChannel;

/**
 * A read-only view of one jar inside a memory-mapped file. It is a {@link FileChannel} because the
 * JDK's zip file system reads those by absolute position, without locking. The relative position is
 * kept per thread, so a reader that was mid-read while the channel was swapped in still gets the
 * right bytes. There is no file handle behind it, so interrupting a thread can't close it.
 */
final class MappedJarChannel extends FileChannel {
    private final ByteBuffer data;
    private final ThreadLocal<Long> position = ThreadLocal.withInitial(() -> 0L);

    MappedJarChannel(ByteBuffer data) {
        this.data = data;
    }

    @Override
    public int read(ByteBuffer dst, long from) {
        if (from < 0) {
            throw new IllegalArgumentException("Negative position");
        }
        int size = this.data.capacity();
        if (from >= size) {
            return -1;
        }
        int length = Math.min(dst.remaining(), size - (int) from);
        dst.put(this.data.slice((int) from, length));
        return length;
    }

    @Override
    public int read(ByteBuffer dst) {
        long from = this.position.get();
        int read = this.read(dst, from);
        if (read > 0) {
            this.position.set(from + read);
        }
        return read;
    }

    @Override
    public long read(ByteBuffer[] dsts, int offset, int length) {
        long total = 0;
        for (int i = offset; i < offset + length; i++) {
            while (dsts[i].hasRemaining()) {
                int read = this.read(dsts[i]);
                if (read < 0) {
                    return total == 0 ? -1 : total;
                }
                total += read;
            }
        }
        return total;
    }

    @Override
    public long position() {
        return this.position.get();
    }

    @Override
    public FileChannel position(long newPosition) {
        this.position.set(newPosition);
        return this;
    }

    @Override
    public long size() {
        return this.data.capacity();
    }

    @Override
    public long transferTo(long from, long count, WritableByteChannel target) throws IOException {
        int size = this.data.capacity();
        if (from >= size) {
            return 0;
        }
        return target.write(this.data.slice((int) from, (int) Math.min(count, size - from)));
    }

    @Override
    public void force(boolean metaData) {}

    @Override
    public int write(ByteBuffer src) {
        throw new NonWritableChannelException();
    }

    @Override
    public long write(ByteBuffer[] srcs, int offset, int length) {
        throw new NonWritableChannelException();
    }

    @Override
    public int write(ByteBuffer src, long to) {
        throw new NonWritableChannelException();
    }

    @Override
    public FileChannel truncate(long size) {
        throw new NonWritableChannelException();
    }

    @Override
    public long transferFrom(ReadableByteChannel src, long to, long count) {
        throw new NonWritableChannelException();
    }

    @Override
    public MappedByteBuffer map(MapMode mode, long from, long size) {
        throw new UnsupportedOperationException();
    }

    @Override
    public FileLock lock(long from, long size, boolean shared) {
        throw new UnsupportedOperationException();
    }

    @Override
    public FileLock tryLock(long from, long size, boolean shared) {
        throw new UnsupportedOperationException();
    }

    @Override
    protected void implCloseChannel() {}
}

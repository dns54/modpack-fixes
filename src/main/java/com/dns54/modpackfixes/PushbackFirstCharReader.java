package com.dns54.modpackfixes;

import java.io.IOException;
import java.io.Reader;
import java.util.Objects;

/** Re-emits one already-consumed character, then delegates to the original reader. */
public final class PushbackFirstCharReader extends Reader {
    private final Reader delegate;
    private final char first;
    private boolean firstPending = true;
    private boolean closed;

    public PushbackFirstCharReader(char first, Reader delegate) {
        this.first = first;
        this.delegate = delegate;
    }

    @Override
    public int read(char[] buffer, int offset, int length) throws IOException {
        Objects.checkFromIndexSize(offset, length, buffer.length);
        ensureOpen();
        if (length == 0) {
            return 0;
        }
        if (firstPending) {
            firstPending = false;
            buffer[offset] = first;
            if (length == 1) {
                return 1;
            }
            int read = delegate.read(buffer, offset + 1, length - 1);
            return read < 0 ? 1 : read + 1;
        }
        return delegate.read(buffer, offset, length);
    }

    @Override
    public boolean ready() throws IOException {
        ensureOpen();
        return firstPending || delegate.ready();
    }

    @Override
    public void close() throws IOException {
        if (!closed) {
            closed = true;
            delegate.close();
        }
    }

    private void ensureOpen() throws IOException {
        if (closed) {
            throw new IOException("Reader is closed");
        }
    }
}

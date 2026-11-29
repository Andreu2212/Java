package java4.practice1;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;

/**
 * Reader для демонстрации ошибки закрытия. Данные читаются из строки, а
 * {@link #close()} при необходимости выбрасывает {@link IOException}.
 */
public final class FailingCloseReader extends Reader {

    private final StringReader delegate;
    private final boolean failOnClose;
    private boolean closed;

    public FailingCloseReader(String data, boolean failOnClose) {
        this.delegate = new StringReader(data);
        this.failOnClose = failOnClose;
    }

    @Override
    public int read(char[] buffer, int offset, int length) throws IOException {
        return delegate.read(buffer, offset, length);
    }

    @Override
    public void close() throws IOException {
        delegate.close();
        closed = true;
        if (failOnClose) {
            throw new IOException("close failed");
        }
    }

    public boolean isClosed() {
        return closed;
    }
}

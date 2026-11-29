package java4.practice7;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;

public final class AtomicFileWriter {
    public MoveResult writeAtomically(Path target, String content) throws IOException {
        Path absoluteTarget = target.toAbsolutePath();
        Path directory = absoluteTarget.getParent();
        Path temp = Files.createTempFile(directory, absoluteTarget.getFileName().toString(), ".tmp");
        try {
            Files.writeString(
                    temp,
                    content,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE
            );
            boolean atomic = true;
            try {
                Files.move(temp, absoluteTarget, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                atomic = false;
                Files.move(temp, absoluteTarget, StandardCopyOption.REPLACE_EXISTING);
            }
            return new MoveResult(absoluteTarget, atomic);
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    public record MoveResult(Path target, boolean atomic) {
    }
}

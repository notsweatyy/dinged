package dinged;

import javax.sound.sampled.AudioInputStream;
import java.io.IOException;
import java.nio.file.Path;

final class Vorbis {
    static AudioInputStream open(Path path) throws IOException {
        return StbVorbis.open(path);
    }
}

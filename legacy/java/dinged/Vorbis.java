package dinged;

import paulscode.sound.SoundBuffer;
import paulscode.sound.codecs.CodecJOrbis;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

final class Vorbis {
    static AudioInputStream open(Path path) throws IOException {
        if (Files.size(path) > 16 * 1024 * 1024) throw new IOException("Ogg file exceeds 16 MiB");
        CodecJOrbis decoder = new CodecJOrbis();
        try {
            if (!decoder.initialize(path.toUri().toURL())) throw new IOException("Cannot decode Ogg file");
            AudioFormat format = decoder.getAudioFormat();
            ByteArrayOutputStream pcm = new ByteArrayOutputStream();
            while (!decoder.endOfStream()) {
                SoundBuffer buffer = decoder.read();
                if (buffer == null || buffer.audioData.length == 0) break;
                if (pcm.size() + buffer.audioData.length > format.getFrameRate() * format.getFrameSize() * 30) {
                    throw new IOException("Ogg file exceeds 30 seconds");
                }
                pcm.write(buffer.audioData);
            }
            if (pcm.size() == 0) throw new IOException("Empty Ogg file");
            AudioInputStream input = new AudioInputStream(new ByteArrayInputStream(pcm.toByteArray()),
                    format, pcm.size() / format.getFrameSize());
            return AudioSystem.getAudioInputStream(Audio.pcm(format.getSampleRate(), format.getChannels()), input);
        } finally {
            decoder.cleanup();
        }
    }
}

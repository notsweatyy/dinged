package dinged;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Path;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.logging.Level;

final class Audio {
    private static final ExecutorService OUTPUT = Executors.newSingleThreadExecutor(new ThreadFactory() {
        @Override
        public Thread newThread(Runnable task) {
            Thread thread = new Thread(task, "Dinged audio");
            thread.setDaemon(true);
            return thread;
        }
    });

    interface Decoder {
        AudioInputStream open(Path path) throws IOException, UnsupportedAudioFileException;
    }

    static void play(Path path, int volume) {
        play(path, volume, null);
    }

    static void play(final Path path, final int volume, final Decoder decoder) {
        OUTPUT.execute(new Runnable() {
            @Override
            public void run() {
                try (AudioInputStream input = decoder == null ? open(path) : decoder.open(path)) {
                    write(input, volume);
                } catch (Exception | LinkageError ex) {
                    Dinged.LOG.log(Level.WARNING, "Could not play " + (path == null ? "chime" : path), ex);
                    if (path != null) play(null, volume);
                }
            }
        });
    }

    static AudioInputStream open(Path path) throws IOException, UnsupportedAudioFileException {
        if (path == null) return chime();
        if (path.toString().toLowerCase(Locale.ROOT).endsWith(".ogg")) return Vorbis.open(path);
        AudioInputStream input = AudioSystem.getAudioInputStream(path.toFile());
        AudioFormat format = input.getFormat();
        try {
            return AudioSystem.getAudioInputStream(pcm(format.getSampleRate(), format.getChannels()), input);
        } catch (IllegalArgumentException ex) {
            input.close();
            throw ex;
        }
    }

    static AudioFormat pcm(float rate, int channels) {
        return new AudioFormat(rate, 16, channels, true, false);
    }

    private static AudioInputStream chime() {
        int rate = 44100;
        int frames = rate / 2;
        ByteBuffer data = ByteBuffer.allocate(frames * 2).order(ByteOrder.LITTLE_ENDIAN);
        for (int i = 0; i < frames; i++) {
            double t = (double) i / rate;
            double phase = 2 * Math.PI * 1046.5 * t;
            double tone = Math.sin(phase) + 0.35 * Math.sin(phase * 1.5);
            data.putShort((short) (16000 * tone * Math.min(1, t * 400) * Math.exp(-14 * t)));
        }
        return new AudioInputStream(new ByteArrayInputStream(data.array()), pcm(rate, 1), frames);
    }

    private static void write(AudioInputStream input, int volume) throws IOException, LineUnavailableException {
        AudioFormat format = input.getFormat();
        try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
            line.open(format);
            line.start();
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) != -1) {
                scale(buffer, count, volume);
                line.write(buffer, 0, count);
            }
            line.drain();
        }
    }

    static void scale(byte[] data, int count, int volume) {
        ByteBuffer samples = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
        for (int i = 0; i < count; i += 2) {
            samples.putShort(i, (short) (samples.getShort(i) * volume / 100));
        }
    }
}

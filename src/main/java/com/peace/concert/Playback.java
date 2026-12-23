package com.peace.concert;

import de.maxhenkel.voicechat.api.audiochannel.LocationalAudioChannel;
import de.maxhenkel.voicechat.api.opus.OpusEncoder;

import java.util.*;
import java.util.concurrent.*;

/** Ekta frame ekbar encode kore shob speaker e ekshathe pathay, tai sync thake. */
public class Playback {
    private final ScheduledExecutorService timer = Executors.newSingleThreadScheduledExecutor();
    private final OpusEncoder encoder;
    private final short[] pcm;
    private final Runnable onFinish;
    public final List<LocationalAudioChannel> channels = new CopyOnWriteArrayList<>();
    private int position;
    private final Sound sound;
    private final Equalizer equalizer = new Equalizer();
    private volatile boolean stopped;

    public Playback(OpusEncoder encoder, short[] pcm, Sound sound, Runnable onFinish) {
        this.sound = sound;
        this.encoder = encoder;
        this.pcm = pcm;
        this.onFinish = onFinish;
    }

    public void start() {
        timer.scheduleAtFixedRate(this::tick, 0, 20, TimeUnit.MILLISECONDS);
    }

    private void tick() {
        if (stopped) return;
        if (position >= pcm.length && sound.loop && pcm.length > 0) position = 0;
        if (position >= pcm.length) {
            stop();
            onFinish.run();
            return;
        }
        short[] frame = new short[960];
        System.arraycopy(pcm, position, frame, 0, Math.min(960, pcm.length - position));
        position += 960;
        equalizer.process(frame, sound);
        byte[] data = encoder.encode(frame);
        for (LocationalAudioChannel channel : channels) channel.send(data);
    }

    public synchronized void stop() {
        if (stopped) return;
        stopped = true;
        timer.execute(() -> {
            for (LocationalAudioChannel channel : channels) channel.flush();
            encoder.close();
        });
        timer.shutdown();
    }
}

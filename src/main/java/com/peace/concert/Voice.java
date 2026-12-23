package com.peace.concert;

import java.util.function.Consumer;

import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.VoicechatServerApi;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import de.maxhenkel.voicechat.api.events.MicrophonePacketEvent;
import de.maxhenkel.voicechat.api.events.VoicechatServerStartedEvent;

public class Voice implements VoicechatPlugin {
    public volatile VoicechatServerApi api;

    public volatile Consumer<MicrophonePacketEvent> mic;

    @Override
    public String getPluginId() { return "peaceconcert"; }

    @Override
    public void registerEvents(EventRegistration registration) {
        registration.registerEvent(VoicechatServerStartedEvent.class, e -> api = e.getVoicechat());
        registration.registerEvent(MicrophonePacketEvent.class, e -> {
            if (mic != null) mic.accept(e);
        });
    }
}

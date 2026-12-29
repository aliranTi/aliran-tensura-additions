package com.ali.tensuraaliaddon.registry;

import com.ali.tensuraaliaddon.TensuraAliAddon;
import com.ali.tensuraaliaddon.race.chimera.ChimeraData;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Persistent NeoForge Data Attachments for Aliran Tensura Additions.
 */
public final class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, TensuraAliAddon.MOD_ID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<ChimeraData>> CHIMERA_DATA =
            ATTACHMENTS.register("chimera_data", () -> AttachmentType.builder(ChimeraData::new)
                    .serialize(ChimeraData.CODEC)
                    .copyOnDeath()
                    .build());

    private ModAttachments() {
    }

    public static void register(IEventBus modEventBus) {
        ATTACHMENTS.register(modEventBus);
    }
}

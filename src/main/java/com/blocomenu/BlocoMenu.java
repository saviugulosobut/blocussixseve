package com.blocomenu;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public class BlocoMenu implements ModInitializer {
	// true = só criativo ou OP pode pegar blocos. false = qualquer jogador.
	private static final boolean REQUIRE_PERMISSION = false;

	@Override
	public void onInitialize() {
		PayloadTypeRegistry.playC2S().register(GiveBlockPayload.ID, GiveBlockPayload.CODEC);

		ServerPlayNetworking.registerGlobalReceiver(GiveBlockPayload.ID, (payload, context) -> {
			ServerPlayerEntity player = context.player();

			if (REQUIRE_PERMISSION
					&& !player.isCreative()
					&& !context.server().getPlayerManager().isOperator(player.getGameProfile())) {
				return;
			}

			Item item = Registries.ITEM.get(payload.itemId());
			if (item == Items.AIR) return;

			int count = Math.max(1, Math.min(payload.count(), item.getMaxCount()));
			ItemStack stack = new ItemStack(item, count);
			player.getInventory().insertStack(stack);
			if (!stack.isEmpty()) {
				player.dropItem(stack, false);
			}
			player.sendMessage(Text.literal("Recebido: " + count + "x ").append(item.getName()), true);
		});
	}
}

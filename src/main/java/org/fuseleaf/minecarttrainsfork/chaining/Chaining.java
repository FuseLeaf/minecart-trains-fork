package org.fuseleaf.minecarttrainsfork.chaining;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import org.fuseleaf.minecarttrainsfork.MinecartTrainsFork;
import org.fuseleaf.minecarttrainsfork.network.NetworkManager;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class Chaining {

    private static InteractionResult link(ItemStack stack, AbstractMinecart cart, Player player, InteractionHand hand, Level world, @NonNull DataComponentType<@NonNull UUID> parentID) {
        if (
            player.isShiftKeyDown()
            && stack.is(Items.IRON_CHAIN)
            && world instanceof ServerLevel server
        ) {
            @Nullable UUID uuid = stack.get(parentID);

            if (uuid != null && !cart.getUUID().equals(uuid)) {
                if (server.getEntity(uuid) instanceof AbstractMinecart parent) {

                    Chainable parentIChainable = (Chainable)parent;
                    Chainable cartIChainable = (Chainable)cart;

                    Set<Chainable> train = new HashSet<>();
                    train.add(parentIChainable);

                    AbstractMinecart nextChainedParent;

                    while ((nextChainedParent = (parentIChainable).getChainedParent()) != null && !train.contains((Chainable)nextChainedParent)) {
                        train.add((Chainable)nextChainedParent);
                    }

                    if (train.contains(cartIChainable) || (parentIChainable).getChainedChild() != null) {
                        player.sendOverlayMessage(Component.translatable(MinecartTrainsFork.MOD_ID + " ")
                            .append(Component.translatable("message.minecart-trains-fork.invalid_chaining"))
                            .withStyle(ChatFormatting.RED));

                        return InteractionResult.PASS;
                    } else {

                        if ((cartIChainable).getChainedParent() != null) {
                            Chainable.unsetChainedParentChild(cartIChainable, (Chainable)((cartIChainable).getChainedParent()));
                        }

                        Chainable.setChainedParentChild(parentIChainable, cartIChainable);

                        NetworkManager.sendRelationshipPayload(cart.getUUID(), parent.getUUID(), world);
                    }
                } else {
                    stack.remove(parentID);
                }

                world.playSound(null, cart.getX(), cart.getY(), cart.getZ(), Objects.requireNonNull(SoundEvents.CHAIN.placeSound().get()), SoundSource.NEUTRAL, 1f, 1.1f);

                if (!player.isCreative()) {
                    stack.shrink(1);
                }

                stack.remove(parentID);
            } else {
                stack.set(parentID, cart.getUUID());
                world.playSound(null, cart.getX(), cart.getY(), cart.getZ(), Objects.requireNonNull(SoundEvents.CHAIN.hitSound().get()), SoundSource.NEUTRAL, 1f, 1.1f);
            }

            return InteractionResult.SUCCESS;

        } else {
            return InteractionResult.PASS;
        }
    }

    private static InteractionResult unlink(Player player, ItemStack stack, AbstractMinecart cart, Level world, InteractionHand hand) {
        if (player.isShiftKeyDown() && stack.is(ItemTags.AXES)) {
            Chainable icu = (Chainable)(Object)cart;

            if (!player.isCreative() && (icu.getParentUUID() != null || icu.getChildUUID() != null) && hand != null) {
                stack.hurtAndBreak(1, player, hand);
            }

            if (!world.isClientSide()) {
                ServerLevel serverWorld = (ServerLevel)world;
                Connection.unlink(icu, serverWorld);
            }

            return InteractionResult.SUCCESS;

        } else {
            return InteractionResult.PASS;
        }
    }

    public static @NonNull InteractionResult handle(Entity entity, Player player, InteractionHand hand, Level world, @NonNull DataComponentType<@NonNull UUID> parentID) {
        if (entity instanceof AbstractMinecart cart && hand != null) {
            ItemStack stack = player.getItemInHand(hand);

            // link
            InteractionResult linkResult = link(stack, cart, player, hand, world, parentID);

            if (linkResult == InteractionResult.SUCCESS) {
                return InteractionResult.SUCCESS;
            }

            // unlink
            InteractionResult unlinkResult = unlink(player, stack, cart, world, hand);

            if (unlinkResult == InteractionResult.SUCCESS) {
                return InteractionResult.SUCCESS;
            }
        }

        return InteractionResult.PASS;
    }
}

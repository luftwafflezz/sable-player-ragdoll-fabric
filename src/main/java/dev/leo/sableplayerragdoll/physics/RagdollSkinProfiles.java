package dev.leo.sableplayerragdoll.physics;

import com.google.common.collect.ImmutableMultimap;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import java.util.UUID;
import javax.annotation.Nullable;

public final class RagdollSkinProfiles {
   private RagdollSkinProfiles() {
   }

   public static GameProfile create(UUID id, String name, @Nullable Property textures) {
      return textures == null
         ? new GameProfile(id, name)
         : new GameProfile(id, name, new PropertyMap(ImmutableMultimap.of("textures", textures)));
   }
}

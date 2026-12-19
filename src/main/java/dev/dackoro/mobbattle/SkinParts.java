package dev.dackoro.mobbattle;

import com.hypixel.hytale.server.core.cosmetics.CosmeticRegistry;
import com.hypixel.hytale.server.core.cosmetics.PlayerSkinPart;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The cosmetic parts of one skin slot, on every server version (2026-12-19).
 * <p>
 * Update 9 (0.9.0-pre) removed CosmeticRegistry's 20 per-slot getters (getHaircuts(), getCapes(), ...) for
 * {@code getParts(PlayerSkinPartType)}; 0.7 and 0.8 only have the getters (javap on the 0.8.1 release jar). So the
 * main code, which compiles against all of them, asks through here: getParts when the server has it, else the old
 * getter. Both are looked up once per slot.
 */
enum SkinParts {
    BODY_CHARACTERISTIC("BodyCharacteristic", "getBodyCharacteristics"),
    UNDERWEAR("Underwear", "getUnderwear"),
    FACE("Face", "getFaces"),
    EYES("Eyes", "getEyes"),
    EARS("Ears", "getEars"),
    MOUTH("Mouth", "getMouths"),
    EYEBROWS("Eyebrows", "getEyebrows"),
    FACIAL_HAIR("FacialHair", "getFacialHairs"),
    HAIRCUT("Haircut", "getHaircuts"),
    SKIN_FEATURE("SkinFeature", "getSkinFeatures"),
    HEAD_ACCESSORY("HeadAccessory", "getHeadAccessories"),
    FACE_ACCESSORY("FaceAccessory", "getFaceAccessories"),
    EAR_ACCESSORY("EarAccessory", "getEarAccessories"),
    UNDERTOP("Undertop", "getUndertops"),
    OVERTOP("Overtop", "getOvertops"),
    PANTS("Pants", "getPants"),
    OVERPANTS("Overpants", "getOverpants"),
    SHOES("Shoes", "getShoes"),
    GLOVES("Gloves", "getGloves"),
    CAPE("Cape", "getCapes");

    /** PlayerSkinPartType constant name in 0.9 (0.8's enum said Undertops/Overtops, but 0.8 has the getters). */
    private final String typeName;
    private final String getter;

    SkinParts(String typeName, String getter) {
        this.typeName = typeName;
        this.getter = getter;
    }

    /** One reader per slot: {@code getParts(type)} bound to its enum constant, or the old getter. */
    private record Reader(Method method, Object arg) {
    }

    private static final Map<SkinParts, Reader> READERS = new ConcurrentHashMap<>();
    /** getParts(PlayerSkinPartType) when the server has it (0.9+), else null; looked up once. */
    private static volatile Method getParts;
    private static volatile boolean looked;

    /** This slot's parts by id, or an empty map when neither API answers (logged once per slot). */
    @SuppressWarnings("unchecked")
    Map<String, PlayerSkinPart> of(CosmeticRegistry reg) {
        Reader reader = READERS.computeIfAbsent(this, SkinParts::reader);
        if (reader.method() == null) return Map.of();
        try {
            Object parts = reader.arg() != null ? reader.method().invoke(reg, reader.arg()) : reader.method().invoke(reg);
            return parts != null ? (Map<String, PlayerSkinPart>) parts : Map.of();
        } catch (ReflectiveOperationException | RuntimeException e) {
            MobBattlePlugin.log("Skin parts of " + typeName + " not read: " + e);
            return Map.of();
        }
    }

    private static Reader reader(SkinParts slot) {
        Method parts = newApi();
        if (parts != null) {
            for (Object constant : parts.getParameterTypes()[0].getEnumConstants()) {
                if (((Enum<?>) constant).name().equals(slot.typeName)) return new Reader(parts, constant);
            }
        }
        try {
            return new Reader(CosmeticRegistry.class.getMethod(slot.getter), null);
        } catch (NoSuchMethodException e) {
            MobBattlePlugin.log("No way to read the " + slot.typeName + " skin parts on this server");
            return new Reader(null, null);
        }
    }

    private static Method newApi() {
        if (!looked) {
            synchronized (SkinParts.class) {
                if (!looked) {
                    try {
                        Class<?> type = Class.forName("com.hypixel.hytale.server.core.cosmetics.PlayerSkinPartType",
                                false, SkinParts.class.getClassLoader());
                        getParts = CosmeticRegistry.class.getMethod("getParts", type);
                    } catch (ClassNotFoundException | NoSuchMethodException e) {
                        getParts = null;
                    }
                    looked = true;
                }
            }
        }
        return getParts;
    }
}

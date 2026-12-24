package dev.plumpack.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public final class PlumBindManager {
    private static final Map<String, Integer> BINDS = new LinkedHashMap<>();
    private static final Map<Integer, Boolean> WAS_DOWN = new LinkedHashMap<>();
    private static boolean initialized;
    private static boolean freelookToggleState;

    private PlumBindManager() {}

    public static void initialize() {
        if (initialized) return;
        initialized = true;
        ClientTickEvents.END_CLIENT_TICK.register(PlumBindManager::tick);
    }

    private static void tick(MinecraftClient client) {
        if (client.getWindow() == null) return;
        if (!BINDS.containsKey("freelook")) {
            BINDS.put("freelook", GLFW.GLFW_KEY_LEFT_ALT);
            WAS_DOWN.put(GLFW.GLFW_KEY_LEFT_ALT, false);
        }
        long window = client.getWindow().getHandle();
        for (Map.Entry<String, Integer> entry : BINDS.entrySet()) {
            int key = entry.getValue();
            boolean down = GLFW.glfwGetKey(window, key) == GLFW.GLFW_PRESS;
            boolean wasDown = WAS_DOWN.getOrDefault(key, false);
            WAS_DOWN.put(key, down);
            if (entry.getKey().equals("freelook")) {
                if (client.currentScreen != null || client.player == null) {
                    PlumPackFeatures.freelook = false;
                    freelookToggleState = false;
                    continue;
                }
                if (PlumPackFeatures.freelookHoldMode) {
                    PlumPackFeatures.freelook = down;
                    if (down != wasDown) PlumPackSounds.feature(down);
                    if (down && !wasDown) {
                        PlumPackFeatures.freelookYaw = client.player.getYaw();
                        PlumPackFeatures.freelookPitch = client.player.getPitch();
                    }
                } else if (down && !wasDown) {
                    freelookToggleState = !freelookToggleState;
                    PlumPackFeatures.freelook = freelookToggleState;
                    PlumPackSounds.feature(freelookToggleState);
                    if (freelookToggleState) {
                        PlumPackFeatures.freelookYaw = client.player.getYaw();
                        PlumPackFeatures.freelookPitch = client.player.getPitch();
                    }
                }
                continue;
            }
            if (down && !wasDown && client.currentScreen == null) {
                toggle(entry.getKey());
                PlumPackSounds.feature(isEnabled(entry.getKey()));
                PlumPackConfig.save();
                if (client.player != null) {
                    client.player.sendMessage(Text.literal("§dPlumPack §7» §f" + displayName(entry.getKey())
                            + (isEnabled(entry.getKey()) ? " §aвключён" : " §cвыключен")), true);
                }
            }
        }
    }

    public static boolean handleChatCommand(String message, MinecraftClient client) {
        if (message == null || !message.startsWith(".")) return false;
        String[] args = message.trim().split("\\s+");
        if (args.length == 0) return false;
        String command = args[0].toLowerCase(Locale.ROOT);
        if (!command.equals(".bind") && !command.equals(".unbind")) return false;

        if (client.player == null) return true;
        if (command.equals(".bind")) {
            if (args.length != 4 || !args[1].equalsIgnoreCase("add")) {
                feedback(client, "Использование: .bind add <функция> <клавиша>");
                return true;
            }
            String module = normalizeModule(args[2]);
            if (module == null) {
                feedback(client, "Неизвестная функция. Доступно: " + String.join(", ", moduleNames()));
                return true;
            }
            int key = parseKey(args[3]);
            if (key == GLFW.GLFW_KEY_UNKNOWN) {
                feedback(client, "Неизвестная клавиша: " + args[3]);
                return true;
            }
            String owner = null;
            for (Map.Entry<String, Integer> entry : BINDS.entrySet()) {
                if (entry.getValue() == key && !entry.getKey().equals(module)) {
                    owner = entry.getKey();
                    break;
                }
            }
            if (owner != null) {
                feedback(client, "Клавиша уже назначена на " + displayName(owner) + ". Сначала удали старый бинд.");
                return true;
            }
            BINDS.put(module, key);
            WAS_DOWN.put(key, false);
            PlumPackConfig.save();
            feedback(client, "Бинд установлен: " + displayName(module) + " → " + args[3].toUpperCase(Locale.ROOT));
            return true;
        }

        if (args.length != 2) {
            feedback(client, "Использование: .unbind <функция>");
            return true;
        }
        String module = normalizeModule(args[1]);
        if (module == null) {
            feedback(client, "Неизвестная функция. Доступно: " + String.join(", ", moduleNames()));
            return true;
        }
        Integer removed = BINDS.remove(module);
        if (removed == null) feedback(client, "У " + displayName(module) + " нет бинда.");
        else {
            WAS_DOWN.remove(removed);
            PlumPackConfig.save();
            feedback(client, "Бинд удалён: " + displayName(module));
        }
        return true;
    }

    public static String getBindName(String module) {
        Integer key = BINDS.get(module);
        if (key == null && module.equals("freelook")) key = GLFW.GLFW_KEY_LEFT_ALT;
        return key == null ? "NONE" : keyName(key).toUpperCase(Locale.ROOT);
    }

    static void loadBind(String module, String keyName) {
        String normalized = normalizeModule(module);
        int key = parseKey(keyName);
        if (normalized != null && key != GLFW.GLFW_KEY_UNKNOWN) {
            BINDS.put(normalized, key);
            WAS_DOWN.put(key, false);
        }
    }

    static void writeBinds(java.util.Properties properties) {
        for (Map.Entry<String, Integer> entry : BINDS.entrySet()) {
            properties.setProperty("bind." + entry.getKey(), keyName(entry.getValue()));
        }
    }

    static void clearBinds() {
        BINDS.clear();
        WAS_DOWN.clear();
    }

    private static void feedback(MinecraftClient client, String message) {
        client.player.sendMessage(Text.literal("§dPlumPack §7» §f" + message), false);
    }

    private static String[] moduleNames() {
        return new String[]{"targetesp", "triggerbot", "freecam", "freelook", "autosprint", "xray", "hitboxes", "purplesky", "optimizer", "fpsboost", "fps", "coordinates"};
    }

    private static String normalizeModule(String value) {
        String v = value.toLowerCase(Locale.ROOT).replace("_", "").replace("-", "");
        return switch (v) {
            case "targetesp", "target" -> "targetesp";
            case "triggerbot" -> "triggerbot";
            case "freecam" -> "freecam";
            case "freelook" -> "freelook";
            case "autosprint", "sprint" -> "autosprint";
            case "xray" -> "xray";
            case "hitboxes", "hitbox" -> "hitboxes";
            case "purplesky", "sky" -> "purplesky";
            case "optimizer" -> "optimizer";
            case "fpsboost" -> "fpsboost";
            case "fps", "fpshud" -> "fps";
            case "coordinates", "coords" -> "coordinates";
            default -> null;
        };
    }

    private static String displayName(String module) {
        return switch (module) {
            case "targetesp" -> "Target ESP";
            case "triggerbot" -> "TriggerBot";
            case "freecam" -> "Freecam";
            case "freelook" -> "Freelook";
            case "autosprint" -> "AutoSprint";
            case "xray" -> "Xray";
            case "hitboxes" -> "Hitboxes";
            case "purplesky" -> "Purple Sky";
            case "optimizer" -> "Optimizer";
            case "fpsboost" -> "FPS Boost";
            case "fps" -> "FPS HUD";
            case "coordinates" -> "Coordinates HUD";
            default -> module;
        };
    }

    private static boolean isEnabled(String module) {
        return switch (module) {
            case "targetesp" -> PlumPackFeatures.targetEsp;
            case "triggerbot" -> PlumPackFeatures.triggerBot;
            case "freecam" -> PlumPackFeatures.freecam;
            case "freelook" -> PlumPackFeatures.freelook;
            case "autosprint" -> PlumPackFeatures.autoSprint;
            case "xray" -> PlumPackFeatures.xray;
            case "hitboxes" -> PlumPackFeatures.hitboxes;
            case "purplesky" -> PlumPackFeatures.purpleSky;
            case "optimizer" -> PlumPackFeatures.optimizer;
            case "fpsboost" -> PlumPackFeatures.fpsBoost;
            case "fps" -> PlumPackFeatures.fpsHud;
            case "coordinates" -> PlumPackFeatures.coordinates;
            default -> false;
        };
    }

    private static void toggle(String module) {
        switch (module) {
            case "targetesp" -> PlumPackFeatures.targetEsp = !PlumPackFeatures.targetEsp;
            case "triggerbot" -> PlumPackFeatures.triggerBot = !PlumPackFeatures.triggerBot;
            case "freecam" -> PlumPackFeatures.freecam = !PlumPackFeatures.freecam;
            case "autosprint" -> PlumPackFeatures.autoSprint = !PlumPackFeatures.autoSprint;
            case "xray" -> PlumPackFeatures.xray = !PlumPackFeatures.xray;
            case "hitboxes" -> PlumPackFeatures.hitboxes = !PlumPackFeatures.hitboxes;
            case "purplesky" -> PlumPackFeatures.purpleSky = !PlumPackFeatures.purpleSky;
            case "optimizer" -> PlumPackFeatures.optimizer = !PlumPackFeatures.optimizer;
            case "fpsboost" -> PlumPackFeatures.fpsBoost = !PlumPackFeatures.fpsBoost;
            case "fps" -> PlumPackFeatures.fpsHud = !PlumPackFeatures.fpsHud;
            case "coordinates" -> PlumPackFeatures.coordinates = !PlumPackFeatures.coordinates;
        }
    }

    private static int parseKey(String value) {
        String key = value.toLowerCase(Locale.ROOT);
        if (key.length() == 1) {
            char c = key.charAt(0);
            if (c >= 'a' && c <= 'z') return GLFW.GLFW_KEY_A + (c - 'a');
            if (c >= '0' && c <= '9') return c == '0' ? GLFW.GLFW_KEY_0 : GLFW.GLFW_KEY_1 + (c - '1');
        }
        return switch (key) {
            case "space" -> GLFW.GLFW_KEY_SPACE;
            case "enter", "return" -> GLFW.GLFW_KEY_ENTER;
            case "tab" -> GLFW.GLFW_KEY_TAB;
            case "escape", "esc" -> GLFW.GLFW_KEY_ESCAPE;
            case "shift", "left_shift", "lshift" -> GLFW.GLFW_KEY_LEFT_SHIFT;
            case "right_shift", "rshift" -> GLFW.GLFW_KEY_RIGHT_SHIFT;
            case "ctrl", "control", "left_control" -> GLFW.GLFW_KEY_LEFT_CONTROL;
            case "right_control" -> GLFW.GLFW_KEY_RIGHT_CONTROL;
            case "alt", "left_alt" -> GLFW.GLFW_KEY_LEFT_ALT;
            case "right_alt" -> GLFW.GLFW_KEY_RIGHT_ALT;
            case "up" -> GLFW.GLFW_KEY_UP;
            case "down" -> GLFW.GLFW_KEY_DOWN;
            case "left" -> GLFW.GLFW_KEY_LEFT;
            case "right" -> GLFW.GLFW_KEY_RIGHT;
            case "insert" -> GLFW.GLFW_KEY_INSERT;
            case "delete", "del" -> GLFW.GLFW_KEY_DELETE;
            case "home" -> GLFW.GLFW_KEY_HOME;
            case "end" -> GLFW.GLFW_KEY_END;
            case "page_up" -> GLFW.GLFW_KEY_PAGE_UP;
            case "page_down" -> GLFW.GLFW_KEY_PAGE_DOWN;
            case "caps_lock" -> GLFW.GLFW_KEY_CAPS_LOCK;
            case "backspace" -> GLFW.GLFW_KEY_BACKSPACE;
            default -> parseFunctionKey(key);
        };
    }

    private static int parseFunctionKey(String key) {
        if (key.length() >= 2 && key.charAt(0) == 'f') {
            try {
                int n = Integer.parseInt(key.substring(1));
                if (n >= 1 && n <= 12) return GLFW.GLFW_KEY_F1 + n - 1;
            } catch (NumberFormatException ignored) {}
        }
        return GLFW.GLFW_KEY_UNKNOWN;
    }

    private static String keyName(int key) {
        if (key >= GLFW.GLFW_KEY_A && key <= GLFW.GLFW_KEY_Z) return Character.toString((char)('a' + key - GLFW.GLFW_KEY_A));
        if (key >= GLFW.GLFW_KEY_0 && key <= GLFW.GLFW_KEY_9) return Character.toString((char)('0' + key - GLFW.GLFW_KEY_0));
        if (key >= GLFW.GLFW_KEY_F1 && key <= GLFW.GLFW_KEY_F12) return "f" + (key - GLFW.GLFW_KEY_F1 + 1);
        return switch (key) {
            case GLFW.GLFW_KEY_SPACE -> "space";
            case GLFW.GLFW_KEY_ENTER -> "enter";
            case GLFW.GLFW_KEY_TAB -> "tab";
            case GLFW.GLFW_KEY_ESCAPE -> "escape";
            case GLFW.GLFW_KEY_LEFT_SHIFT -> "left_shift";
            case GLFW.GLFW_KEY_RIGHT_SHIFT -> "right_shift";
            case GLFW.GLFW_KEY_LEFT_CONTROL -> "left_control";
            case GLFW.GLFW_KEY_RIGHT_CONTROL -> "right_control";
            case GLFW.GLFW_KEY_LEFT_ALT -> "left_alt";
            case GLFW.GLFW_KEY_RIGHT_ALT -> "right_alt";
            case GLFW.GLFW_KEY_UP -> "up";
            case GLFW.GLFW_KEY_DOWN -> "down";
            case GLFW.GLFW_KEY_LEFT -> "left";
            case GLFW.GLFW_KEY_RIGHT -> "right";
            case GLFW.GLFW_KEY_INSERT -> "insert";
            case GLFW.GLFW_KEY_DELETE -> "delete";
            case GLFW.GLFW_KEY_HOME -> "home";
            case GLFW.GLFW_KEY_END -> "end";
            case GLFW.GLFW_KEY_PAGE_UP -> "page_up";
            case GLFW.GLFW_KEY_PAGE_DOWN -> "page_down";
            case GLFW.GLFW_KEY_CAPS_LOCK -> "caps_lock";
            case GLFW.GLFW_KEY_BACKSPACE -> "backspace";
            default -> "unknown";
        };
    }
}

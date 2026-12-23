package com.cookie.runecore.pages;

import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.modules.i18n.I18nModule;
import com.hypixel.hytale.server.core.util.MessageUtil;
import com.hypixel.hytale.server.core.universe.PlayerRef;

/**
 * Converte textos para {@code String} simples antes de enviá-los em comandos CustomUI.
 * <p>
 * O cliente do Hytale não desserializa {@link Message} em {@code Set .Text}: enviar
 * {@code Message.raw(...)} faz o cliente cair com "No parameterless constructor defined for
 * type 'System.String'". Por isso todo {@code .Text} deve receber uma string já resolvida.
 */
public final class UiText {

    private UiText() {}

    /** Extrai texto plano de um {@link Message} (nome/descrição de item, por exemplo). */
    public static String raw(Message message) {
        if (message == null) return "";
        try {
            String rawText = message.getRawText();
            if (rawText != null) return rawText;
        } catch (Throwable ignored) {
        }
        try {
            String ansi = message.getAnsiMessage();
            if (ansi != null) return ansi;
        } catch (Throwable ignored) {
        }
        try {
            String id = message.getMessageId();
            if (id != null) return id;
        } catch (Throwable ignored) {
        }
        return "";
    }

    /** Extrai texto plano de um {@link Message} resolvendo a tradução no idioma do jogador. */
    public static String raw(Message message, PlayerRef playerRef) {
        if (message == null) return "";
        try {
            String rawText = message.getRawText();
            if (rawText != null) return rawText;
        } catch (Throwable ignored) {
        }
        try {
            String id = message.getMessageId();
            if (id != null) {
                String text = resolve(playerRef == null ? null : playerRef.getLanguage(), id);
                if (text != null) {
                    try {
                        var formatted = message.getFormattedMessage();
                        return MessageUtil.formatText(text, formatted.params, formatted.messageParams);
                    } catch (Throwable ignored) {
                        return text;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return raw(message);
    }

    /** Resolve uma chave de idioma para o idioma do jogador, substituindo pares {@code {chave}, valor}. */
    public static String tr(PlayerRef playerRef, String key, Object... keyValues) {
        String text = resolve(playerRef == null ? null : playerRef.getLanguage(), key);
        if (text == null) text = resolve("en-US", key);
        if (text == null) text = key;
        if (keyValues != null) {
            for (int i = 0; i + 1 < keyValues.length; i += 2) {
                text = text.replace("{" + keyValues[i] + "}", String.valueOf(keyValues[i + 1]));
            }
        }
        return text;
    }

    public static String tr(String key, Object... keyValues) {
        return tr(null, key, keyValues);
    }

    private static String resolve(String language, String key) {
        try {
            I18nModule module = I18nModule.get();
            if (module == null) return null;
            if (language != null && !language.isBlank()) {
                String localized = module.getMessage(language, key);
                if (localized != null) return localized;
            }
            return module.getMessage("en-US", key);
        } catch (Throwable ignored) {
            return null;
        }
    }
}

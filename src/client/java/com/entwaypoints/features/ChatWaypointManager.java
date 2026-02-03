package com.entwaypoints.features;

import com.entwaypoints.data.Waypoint;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.core.BlockPos;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ChatWaypointManager {
    private static final Pattern PARTY_REGEX = Pattern.compile(
            "Party > (?:\\[[^]]*?])? ?(\\w{1,16})(?: [ቾ⚒])?: x: (-?\\d+), y: (-?\\d+), z: (-?\\d+).*"
    );

    private static final Pattern ALL_CHAT_REGEX = Pattern.compile(
            "^(?!Party >).*\\s(?:\\[[^]]*?])? ?(\\w{1,16})(?: [ቾ⚒])?: x: (-?\\d+),? y: (-?\\d+),? z: (-?\\d+).*"
    );

    private static final List<Waypoint> temporaryWaypoints = new ArrayList<>();

    public static void init() {
        ClientReceiveMessageEvents.CHAT.register((message, signedMessage, sender, params, receptionTimestamp) -> {
            String msgContent = message.getString();
            parseMessage(msgContent);
        });

        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (!overlay) {
                parseMessage(message.getString());
            }
        });
    }

    private static void parseMessage(String message) {
        Matcher partyMatcher = PARTY_REGEX.matcher(message);
        if (partyMatcher.matches()) {
            createWaypoint(partyMatcher);
            return;
        }

        Matcher allChatMatcher = ALL_CHAT_REGEX.matcher(message);
        if (allChatMatcher.matches()) {
            createWaypoint(allChatMatcher);
        }
    }

    private static void createWaypoint(Matcher matcher) {
        try {
            String name = matcher.group(1);
            int x = Integer.parseInt(matcher.group(2));
            int y = Integer.parseInt(matcher.group(3));
            int z = Integer.parseInt(matcher.group(4));

            if (x < -5000 || x > 5000 || y < -5000 || y > 5000 || z < -5000 || z > 5000) return;

            BlockPos pos = new BlockPos(x, y, z);

            // Check duplicates
            for (Waypoint wp : temporaryWaypoints) {
                if (wp.getBlockPos().equals(pos)) return;
            }

            // Random color
            Color color = new Color((int) (Math.random() * 0x1000000));

            temporaryWaypoints.add(new Waypoint(name, pos, color, 60000)); // 60 seconds default
        } catch (Exception e) {
            // Ignore parsing errors
        }
    }

    public static List<Waypoint> getWaypoints() {
        temporaryWaypoints.removeIf(Waypoint::isExpired);
        return temporaryWaypoints;
    }

    public static void clear() {
        temporaryWaypoints.clear();
    }
}

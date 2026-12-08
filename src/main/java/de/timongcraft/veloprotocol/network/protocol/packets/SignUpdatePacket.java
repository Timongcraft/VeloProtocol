package de.timongcraft.veloprotocol.network.protocol.packets;

import com.velocitypowered.api.network.ProtocolVersion;
import com.velocitypowered.proxy.protocol.ProtocolUtils;
import com.velocitypowered.proxy.protocol.StateRegistry;
import de.timongcraft.velopacketimpl.network.protocol.packets.core.AbstractPacket;
import de.timongcraft.velopacketimpl.utils.annotations.Since;
import de.timongcraft.veloprotocol.utils.network.Position;
import de.timongcraft.velopacketimpl.shaded.vpacketevents.api.register.PacketRegistration;
import io.netty.buffer.ByteBuf;

import static com.velocitypowered.api.network.ProtocolVersion.*;

/**
 * (latest) Resource Id: 'minecraft:sign_update'
 */
@SuppressWarnings("unused")
public class SignUpdatePacket extends AbstractPacket {

    public static final int LINE_LENGTH_CAP = 384;

    public static void register(boolean encodeOnly) {
        PacketRegistration.of(SignUpdatePacket.class)
                .direction(ProtocolUtils.Direction.SERVERBOUND)
                .packetSupplier(SignUpdatePacket::new)
                .stateRegistry(StateRegistry.PLAY)
                .mapping(0x2B, MINECRAFT_1_18_2, encodeOnly)
                .mapping(0x2D, MINECRAFT_1_19, encodeOnly)
                .mapping(0x2E, MINECRAFT_1_19_1, encodeOnly)
                .mapping(0x31, MINECRAFT_1_20_2, encodeOnly)
                .mapping(0x32, MINECRAFT_1_20_3, encodeOnly)
                .mapping(0x35, MINECRAFT_1_20_5, encodeOnly)
                .mapping(0x37, MINECRAFT_1_21_2, encodeOnly)
                .mapping(0x39, MINECRAFT_1_21_4, encodeOnly)
                .mapping(0x3A, MINECRAFT_1_21_5, encodeOnly)
                .mapping(0x3B, MINECRAFT_1_21_6, encodeOnly)
                .mapping(0x3D, MINECRAFT_26_1, encodeOnly)
                .mapping(0x3E, MINECRAFT_26_3, encodeOnly)
                .register();
    }

    private Position position;
    @Since(MINECRAFT_1_20)
    private boolean frontText = true;
    private String[] lines = new String[4];

    private SignUpdatePacket() {}

    public SignUpdatePacket(Position position, boolean frontText, String[] lines) {
        this.position = position;
        this.frontText = frontText;
        this.lines = lines;
    }

    @Override
    public void decode(ByteBuf buf, ProtocolUtils.Direction direction, ProtocolVersion version) {
        super.decode(buf, direction, version);

        position = Position.read(buf);

        if (version.noLessThan(MINECRAFT_26_3)) {
            for (int i = 0; i < lines.length; i++) {
                //lines[i] = ProtocolUtils.readString(buf, LINE_LENGTH_CAP);

                // circumvent MC-299502
                lines[i] = ProtocolUtils.readString(buf);
                if (lines[i].length() > LINE_LENGTH_CAP) {
                    lines[i] = lines[i].substring(0, LINE_LENGTH_CAP);
                }
            }

            frontText = ProtocolUtils.readVarInt(buf) != 0;
        } else {
            if (version.greaterThan(MINECRAFT_1_19_4)) {
                frontText = buf.readBoolean();
            }

            for (int i = 0; i < lines.length; i++) {
                //lines[i] = ProtocolUtils.readString(buf, LINE_LENGTH_CAP);

                // circumvent MC-299502
                lines[i] = ProtocolUtils.readString(buf);
                if (lines[i].length() > LINE_LENGTH_CAP) {
                    lines[i] = lines[i].substring(0, LINE_LENGTH_CAP);
                }
            }
        }
    }

    @Override
    public void encode(ByteBuf buf, ProtocolUtils.Direction direction, ProtocolVersion version) {
        position.write(buf);

        if (version.noLessThan(MINECRAFT_26_3)) {
            for (String line : lines) {
                ProtocolUtils.writeString(buf, line);
            }

            ProtocolUtils.writeVarInt(buf, frontText ? 1 : 0);
        } else {
            if (version.greaterThan(MINECRAFT_1_19_4)) {
                buf.writeBoolean(frontText);
            }

            for (String line : lines) {
                ProtocolUtils.writeString(buf, line);
            }
        }
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = position;
    }

    @Since(MINECRAFT_1_20)
    public boolean isFrontText() {
        return frontText;
    }

    @Since(MINECRAFT_1_20)
    public void setFrontText(boolean frontText) {
        this.frontText = frontText;
    }

    public String[] getLines() {
        return lines;
    }

    public SignUpdatePacket setLine(int line, String lineContent) {
        if (line < 0 || line > 3) {
            throw new IllegalStateException("line needs to be no less than 0 and no greater than 3");
        }
        if (lineContent.length() > LINE_LENGTH_CAP) {
            throw new IllegalStateException("line can only be " + LINE_LENGTH_CAP + " chars long");
        }
        lines[line] = lineContent;
        return this;
    }

    public void setLines(String[] lines) {
        if (lines.length != 3) {
            throw new IllegalStateException("lines needs to be 3");
        }
        for (String line : lines) {
            if (line.length() > LINE_LENGTH_CAP) {
                throw new IllegalStateException("lines can only be " + LINE_LENGTH_CAP + " chars long");
            }
        }
        this.lines = lines;
    }

}
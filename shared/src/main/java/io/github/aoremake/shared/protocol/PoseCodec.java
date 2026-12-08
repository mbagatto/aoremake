package io.github.aoremake.shared.protocol;

import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.model.Pose;
import io.github.aoremake.shared.model.Position;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/*
 * Lee y escribe una Pose: la posición seguida del código de dirección.
 */
final class PoseCodec {
    private PoseCodec() {}

    static Pose readFrom(DataInputStream in) throws IOException {
        Position position = Position.readFrom(in);
        Direction facing = DirectionCodec.readFrom(in);
        return new Pose(position, facing);
    }

    static void writeTo(DataOutputStream out, Pose pose) throws IOException {
        pose.position().writeTo(out);
        DirectionCodec.writeTo(out, pose.facing());
    }
}

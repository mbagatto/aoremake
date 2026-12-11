package io.github.aoremake.shared.model;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public record PlayerId(int id) {
    public void writeTo(DataOutputStream out) throws IOException { out.writeInt(id); }
    public static PlayerId readFrom(DataInputStream in) throws IOException { return new PlayerId(in.readInt()); }
}

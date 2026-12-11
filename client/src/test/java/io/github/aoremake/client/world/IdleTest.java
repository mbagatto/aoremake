package io.github.aoremake.client.world;

import io.github.aoremake.shared.model.Position;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class IdleTest {
    private final Idle idle = new Idle(new Position(5, 5));

    @Test
    void staysOnItsTileAsTimePasses() {
        // act
        idle.update(10f);

        // assert
        assertThat(idle.position()).isEqualTo(new Point(5, 5));
    }

    @Test
    void isNotWalking() {
        assertThat(idle.walkProgress()).isZero();
    }
}

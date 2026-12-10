package io.github.aoremake.render;

import io.github.aoremake.client.world.Avatar;
import io.github.aoremake.client.world.AvatarView;
import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.model.Pose;
import io.github.aoremake.shared.model.Position;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DepthOrderTest {

    @Test
    void sortsPlayersFromBackToFront() {
        // arrange
        AvatarView front = new Avatar(new Pose(new Position(5, 10), Direction.DOWN));
        AvatarView back = new Avatar(new Pose(new Position(5, 9), Direction.DOWN));

        // act
        List<AvatarView> sorted = DepthOrder.backToFront(List.of(front, back));

        // assert
        assertThat(sorted).containsExactly(back, front);
    }
}

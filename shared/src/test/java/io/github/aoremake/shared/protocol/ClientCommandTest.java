package io.github.aoremake.shared.protocol;

import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.model.PlayerId;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class ClientCommandTest {
    private final CommandHandler handler = mock(CommandHandler.class);

    @Test
    void moveCommandDispatchesItselfToOnMove() {
        // arrange
        MoveCommand move = new MoveCommand(Direction.UP);

        // act
        move.dispatchTo(handler, new PlayerId(7));

        // assert
        verify(handler).onMove(new PlayerId(7), move);
    }
}

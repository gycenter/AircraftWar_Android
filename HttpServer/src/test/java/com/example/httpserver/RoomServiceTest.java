package com.example.httpserver;

import org.junit.Assert;
import org.junit.Test;

public class RoomServiceTest {

    @Test
    public void createRoomReturnsIds() {
        RoomService service = new RoomService();
        ApiResponse<RoomService.CreateRoomResult> response = service.createRoom();

        Assert.assertTrue(response.isSuccess());
        Assert.assertNotNull(response.getData().getRoomId());
        Assert.assertNotNull(response.getData().getPlayerId());
    }

    @Test
    public void secondPlayerCanJoinButThirdCannot() {
        RoomService service = new RoomService();
        ApiResponse<RoomService.CreateRoomResult> created = service.createRoom();

        ApiResponse<RoomService.JoinRoomResult> join1 = service.joinRoom(created.getData().getRoomId());
        ApiResponse<RoomService.JoinRoomResult> join2 = service.joinRoom(created.getData().getRoomId());

        Assert.assertTrue(join1.isSuccess());
        Assert.assertFalse(join2.isSuccess());
    }

    @Test
    public void scoreUpdatesAreVisibleToOpponent() {
        RoomService service = new RoomService();
        ApiResponse<RoomService.CreateRoomResult> created = service.createRoom();
        ApiResponse<RoomService.JoinRoomResult> joined = service.joinRoom(created.getData().getRoomId());

        service.updateRoom(created.getData().getRoomId(), created.getData().getPlayerId(), 120, false);
        ApiResponse<RoomState.Snapshot> state = service.getRoomState(
                created.getData().getRoomId(),
                joined.getData().getPlayerId()
        );

        Assert.assertTrue(state.isSuccess());
        Assert.assertEquals(120, state.getData().getRivalScore());
    }

    @Test
    public void roomFinishesOnlyAfterBothPlayersDie() {
        RoomService service = new RoomService();
        ApiResponse<RoomService.CreateRoomResult> created = service.createRoom();
        ApiResponse<RoomService.JoinRoomResult> joined = service.joinRoom(created.getData().getRoomId());

        ApiResponse<RoomState.Snapshot> first = service.updateRoom(
                created.getData().getRoomId(),
                created.getData().getPlayerId(),
                50,
                true
        );
        ApiResponse<RoomState.Snapshot> second = service.updateRoom(
                created.getData().getRoomId(),
                joined.getData().getPlayerId(),
                60,
                true
        );

        Assert.assertFalse(first.getData().isFinished());
        Assert.assertTrue(second.getData().isFinished());
    }
}

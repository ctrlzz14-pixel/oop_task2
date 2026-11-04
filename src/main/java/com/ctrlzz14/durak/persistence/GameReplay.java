package com.ctrlzz14.durak.persistence;

import com.ctrlzz14.durak.engine.GameEngine;
import com.ctrlzz14.durak.model.Player;
import com.ctrlzz14.durak.move.Move;

import java.util.List;
import java.util.Objects;

/**
 * Воспроизведение партии по журналу ходов.
 */
public final class GameReplay {

    private GameReplay() {
    }

    /**
     * Воспроизводит партию с начала.
     *
     * @param journal журнал ходов
     * @return движок с восстановленной партией
     */
    public static GameEngine replay(MoveJournalData journal) {
        Objects.requireNonNull(journal, "Журнал ходов не должен быть null");
        GameEngine engine = GameEngine.start(
                SnapshotMapper.toRules(journal.rules()),
                journal.playerNames(),
                journal.seed());
        for (MoveData data : journal.moves()) {
            List<Player> players = engine.state().players();
            Move move = SnapshotMapper.toMove(data, players);
            engine.apply(move);
        }
        return engine;
    }

    /**
     * Воспроизводит партию из сохранённой записи.
     *
     * @param record сохранённая партия
     * @return движок с восстановленной партией
     */
    public static GameEngine replay(GameRecord record) {
        Objects.requireNonNull(record, "Запись партии не должна быть null");
        return replay(record.journal());
    }
}

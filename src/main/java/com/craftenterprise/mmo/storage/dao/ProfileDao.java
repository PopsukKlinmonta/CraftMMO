package com.craftenterprise.mmo.storage.dao;

import com.craftenterprise.mmo.profile.PlayerProfile;
import com.craftenterprise.mmo.storage.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

public final class ProfileDao {

    private final Database db;

    public ProfileDao(Database db) { this.db = db; }

    public PlayerProfile load(UUID uuid, String currentName) throws SQLException {
        try (Connection c = db.conn();
             PreparedStatement s = c.prepareStatement("SELECT * FROM profiles WHERE uuid = ?")) {
            s.setString(1, uuid.toString());
            try (ResultSet rs = s.executeQuery()) {
                if (rs.next()) {
                    PlayerProfile p = new PlayerProfile(
                        uuid,
                        rs.getString("name"),
                        rs.getString("class"),
                        rs.getInt("level"),
                        rs.getInt("xp"),
                        rs.getInt("soul_points"),
                        rs.getInt("str_points"),
                        rs.getInt("dex_points"),
                        rs.getInt("int_points"),
                        rs.getInt("def_points"),
                        rs.getInt("agi_points"),
                        rs.getInt("skill_points_total"),
                        rs.getLong("last_seen"),
                        rs.getLong("created_at")
                    );
                    // update name if changed
                    if (!currentName.equals(p.getName())) {
                        p.setName(currentName);
                        save(p);
                    }
                    return p;
                }
            }
        }
        // Create new
        long now = System.currentTimeMillis();
        PlayerProfile p = new PlayerProfile(uuid, currentName, null, 1, 0, 10, 0, 0, 0, 0, 0, 0, now, now);
        save(p);
        return p;
    }

    public void save(PlayerProfile p) throws SQLException {
        try (Connection c = db.conn();
             PreparedStatement s = c.prepareStatement("""
                 INSERT INTO profiles (uuid, name, class, level, xp, soul_points, str_points, dex_points, int_points, def_points, agi_points, skill_points_total, last_seen, created_at)
                 VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                 ON CONFLICT(uuid) DO UPDATE SET
                   name=excluded.name, class=excluded.class, level=excluded.level, xp=excluded.xp,
                   soul_points=excluded.soul_points, str_points=excluded.str_points, dex_points=excluded.dex_points,
                   int_points=excluded.int_points, def_points=excluded.def_points, agi_points=excluded.agi_points,
                   skill_points_total=excluded.skill_points_total, last_seen=excluded.last_seen
                 """)) {
            s.setString(1, p.getUuid().toString());
            s.setString(2, p.getName());
            s.setString(3, p.getPlayerClass());
            s.setInt(4, p.getLevel());
            s.setInt(5, p.getXp());
            s.setInt(6, p.getSoulPoints());
            s.setInt(7, p.getStrPoints());
            s.setInt(8, p.getDexPoints());
            s.setInt(9, p.getIntPoints());
            s.setInt(10, p.getDefPoints());
            s.setInt(11, p.getAgiPoints());
            s.setInt(12, p.getSkillPointsTotal());
            s.setLong(13, p.getLastSeen());
            s.setLong(14, p.getCreatedAt());
            s.executeUpdate();
        }
    }
}

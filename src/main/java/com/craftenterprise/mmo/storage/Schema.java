package com.craftenterprise.mmo.storage;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public final class Schema {

    private Schema() {}

    static void apply(Database db) throws SQLException {
        try (Connection c = db.conn(); Statement s = c.createStatement()) {
            s.execute("""
                CREATE TABLE IF NOT EXISTS profiles (
                  uuid TEXT PRIMARY KEY,
                  name TEXT NOT NULL,
                  class TEXT,
                  level INTEGER NOT NULL DEFAULT 1,
                  xp INTEGER NOT NULL DEFAULT 0,
                  soul_points INTEGER NOT NULL DEFAULT 10,
                  str_points INTEGER NOT NULL DEFAULT 0,
                  dex_points INTEGER NOT NULL DEFAULT 0,
                  int_points INTEGER NOT NULL DEFAULT 0,
                  def_points INTEGER NOT NULL DEFAULT 0,
                  agi_points INTEGER NOT NULL DEFAULT 0,
                  skill_points_total INTEGER NOT NULL DEFAULT 0,
                  last_seen INTEGER NOT NULL,
                  created_at INTEGER NOT NULL
                )
                """);

            s.execute("""
                CREATE TABLE IF NOT EXISTS currency (
                  uuid TEXT PRIMARY KEY,
                  emeralds INTEGER NOT NULL DEFAULT 0
                )
                """);

            s.execute("""
                CREATE TABLE IF NOT EXISTS regions (
                  name TEXT PRIMARY KEY,
                  world TEXT NOT NULL,
                  min_x INTEGER NOT NULL, min_y INTEGER NOT NULL, min_z INTEGER NOT NULL,
                  max_x INTEGER NOT NULL, max_y INTEGER NOT NULL, max_z INTEGER NOT NULL,
                  min_level INTEGER NOT NULL DEFAULT 1,
                  max_level INTEGER NOT NULL DEFAULT 110,
                  title TEXT,
                  subtitle TEXT,
                  music TEXT
                )
                """);

            s.execute("""
                CREATE TABLE IF NOT EXISTS item_templates (
                  id TEXT PRIMARY KEY,
                  name TEXT NOT NULL,
                  type TEXT NOT NULL,
                  rarity TEXT NOT NULL,
                  material TEXT NOT NULL,
                  custom_model_data INTEGER,
                  min_level INTEGER NOT NULL,
                  base_dmg_min INTEGER,
                  base_dmg_max INTEGER,
                  base_def INTEGER,
                  base_hp INTEGER,
                  req_str INTEGER, req_dex INTEGER, req_int INTEGER, req_def INTEGER, req_agi INTEGER,
                  json_extra TEXT
                )
                """);

            s.execute("""
                CREATE TABLE IF NOT EXISTS mob_templates (
                  id TEXT PRIMARY KEY,
                  name TEXT NOT NULL,
                  entity_type TEXT NOT NULL,
                  level INTEGER NOT NULL,
                  health REAL NOT NULL,
                  damage REAL NOT NULL,
                  defense REAL NOT NULL,
                  xp_reward INTEGER NOT NULL,
                  em_reward INTEGER NOT NULL,
                  helmet_material TEXT,
                  helmet_cmd INTEGER,
                  json_extra TEXT
                )
                """);

            s.execute("""
                CREATE TABLE IF NOT EXISTS mob_spawns (
                  id INTEGER PRIMARY KEY AUTOINCREMENT,
                  template_id TEXT NOT NULL,
                  world TEXT NOT NULL,
                  x REAL NOT NULL, y REAL NOT NULL, z REAL NOT NULL,
                  radius REAL NOT NULL DEFAULT 4.0,
                  cooldown_s INTEGER NOT NULL DEFAULT 30,
                  region TEXT
                )
                """);

            s.execute("CREATE INDEX IF NOT EXISTS idx_regions_world ON regions(world)");
            s.execute("CREATE INDEX IF NOT EXISTS idx_mob_spawns_world ON mob_spawns(world)");
            s.execute("CREATE INDEX IF NOT EXISTS idx_mob_spawns_template ON mob_spawns(template_id)");
        }
    }
}

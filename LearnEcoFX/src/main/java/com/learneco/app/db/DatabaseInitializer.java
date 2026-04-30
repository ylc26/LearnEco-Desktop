package com.learneco.app.db;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class DatabaseInitializer {
    private final ConnectionManager connectionManager;

    public DatabaseInitializer(ConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    public void initialize() {
        try (Connection connection = connectionManager.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
            for (String sql : schemaStatements()) {
                statement.execute(sql);
            }
            for (String sql : seedStatements()) {
                statement.execute(sql);
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Impossible d'initialiser la base SQLite.", exception);
        }
    }

    private List<String> schemaStatements() {
        return List.of(
            """
            CREATE TABLE IF NOT EXISTS users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT NOT NULL UNIQUE,
                password_hash TEXT NOT NULL,
                role TEXT NOT NULL CHECK (role IN ('PARENT', 'TEACHER')),
                is_premium INTEGER NOT NULL DEFAULT 0 CHECK (is_premium IN (0, 1)),
                is_active INTEGER NOT NULL DEFAULT 1 CHECK (is_active IN (0, 1)),
                created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
                updated_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS child_profiles (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                adult_owner_id INTEGER NOT NULL,
                display_name TEXT NOT NULL,
                age INTEGER NOT NULL CHECK (age BETWEEN 6 AND 18),
                avatar TEXT NOT NULL,
                login_username TEXT NOT NULL UNIQUE,
                password_hash TEXT NOT NULL,
                theme_color TEXT NOT NULL DEFAULT '#4CAF50',
                score INTEGER NOT NULL DEFAULT 0,
                level INTEGER NOT NULL DEFAULT 1,
                is_active INTEGER NOT NULL DEFAULT 1 CHECK (is_active IN (0, 1)),
                created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
                updated_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (adult_owner_id) REFERENCES users(id) ON DELETE CASCADE
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS missions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                description TEXT NOT NULL,
                icon_key TEXT NOT NULL,
                points INTEGER NOT NULL CHECK (points > 0),
                is_premium INTEGER NOT NULL DEFAULT 0 CHECK (is_premium IN (0, 1)),
                created_by_user_id INTEGER,
                is_custom INTEGER NOT NULL DEFAULT 0 CHECK (is_custom IN (0, 1)),
                is_active INTEGER NOT NULL DEFAULT 1 CHECK (is_active IN (0, 1)),
                created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (created_by_user_id) REFERENCES users(id) ON DELETE SET NULL
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS mission_validations (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                mission_id INTEGER NOT NULL,
                child_profile_id INTEGER NOT NULL,
                status TEXT NOT NULL CHECK (status IN ('NOT_COMPLETED', 'PENDING_VALIDATION', 'VALIDATED')),
                requested_at TEXT,
                reviewed_at TEXT,
                reviewed_by_user_id INTEGER,
                note TEXT,
                UNIQUE (mission_id, child_profile_id),
                FOREIGN KEY (mission_id) REFERENCES missions(id) ON DELETE CASCADE,
                FOREIGN KEY (child_profile_id) REFERENCES child_profiles(id) ON DELETE CASCADE,
                FOREIGN KEY (reviewed_by_user_id) REFERENCES users(id) ON DELETE SET NULL
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS quizzes (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                description TEXT,
                is_premium INTEGER NOT NULL DEFAULT 0 CHECK (is_premium IN (0, 1)),
                created_by_user_id INTEGER,
                is_custom INTEGER NOT NULL DEFAULT 0 CHECK (is_custom IN (0, 1)),
                is_active INTEGER NOT NULL DEFAULT 1 CHECK (is_active IN (0, 1)),
                created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (created_by_user_id) REFERENCES users(id) ON DELETE SET NULL
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS quiz_questions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                quiz_id INTEGER NOT NULL,
                question_text TEXT NOT NULL,
                question_order INTEGER NOT NULL,
                FOREIGN KEY (quiz_id) REFERENCES quizzes(id) ON DELETE CASCADE,
                UNIQUE (quiz_id, question_order)
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS quiz_answers (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                question_id INTEGER NOT NULL,
                answer_text TEXT NOT NULL,
                is_correct INTEGER NOT NULL DEFAULT 0 CHECK (is_correct IN (0, 1)),
                answer_order INTEGER NOT NULL,
                FOREIGN KEY (question_id) REFERENCES quiz_questions(id) ON DELETE CASCADE,
                UNIQUE (question_id, answer_order)
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS quiz_attempts (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                quiz_id INTEGER NOT NULL,
                child_profile_id INTEGER NOT NULL,
                score INTEGER NOT NULL CHECK (score >= 0),
                max_score INTEGER NOT NULL CHECK (max_score > 0),
                attempted_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (quiz_id) REFERENCES quizzes(id) ON DELETE CASCADE,
                FOREIGN KEY (child_profile_id) REFERENCES child_profiles(id) ON DELETE CASCADE
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS mini_games (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                description TEXT NOT NULL,
                icon_key TEXT NOT NULL,
                points INTEGER NOT NULL CHECK (points > 0),
                is_premium INTEGER NOT NULL DEFAULT 1 CHECK (is_premium IN (0, 1)),
                is_active INTEGER NOT NULL DEFAULT 1 CHECK (is_active IN (0, 1))
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS badges (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                description TEXT,
                icon TEXT NOT NULL,
                created_by_user_id INTEGER,
                mission_id INTEGER,
                is_custom INTEGER NOT NULL DEFAULT 0 CHECK (is_custom IN (0, 1)),
                is_active INTEGER NOT NULL DEFAULT 1 CHECK (is_active IN (0, 1)),
                created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (created_by_user_id) REFERENCES users(id) ON DELETE SET NULL,
                FOREIGN KEY (mission_id) REFERENCES missions(id) ON DELETE SET NULL
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS child_badges (
                child_profile_id INTEGER NOT NULL,
                badge_id INTEGER NOT NULL,
                awarded_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
                PRIMARY KEY (child_profile_id, badge_id),
                FOREIGN KEY (child_profile_id) REFERENCES child_profiles(id) ON DELETE CASCADE,
                FOREIGN KEY (badge_id) REFERENCES badges(id) ON DELETE CASCADE
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS statistics_snapshots (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                child_profile_id INTEGER NOT NULL,
                total_score INTEGER NOT NULL,
                level INTEGER NOT NULL,
                missions_completed INTEGER NOT NULL DEFAULT 0,
                quizzes_completed INTEGER NOT NULL DEFAULT 0,
                mini_games_played INTEGER NOT NULL DEFAULT 0,
                snapshot_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (child_profile_id) REFERENCES child_profiles(id) ON DELETE CASCADE
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS settings (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                owner_type TEXT NOT NULL CHECK (owner_type IN ('USER', 'CHILD')),
                owner_id INTEGER NOT NULL,
                notifications_missions INTEGER NOT NULL DEFAULT 1 CHECK (notifications_missions IN (0, 1)),
                notifications_validation INTEGER NOT NULL DEFAULT 1 CHECK (notifications_validation IN (0, 1)),
                notifications_ranking INTEGER NOT NULL DEFAULT 0 CHECK (notifications_ranking IN (0, 1)),
                privacy_mode INTEGER NOT NULL DEFAULT 1 CHECK (privacy_mode IN (0, 1)),
                parental_control_enabled INTEGER NOT NULL DEFAULT 1 CHECK (parental_control_enabled IN (0, 1)),
                updated_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
                UNIQUE (owner_type, owner_id)
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS subscriptions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER NOT NULL REFERENCES users(id),
                start_date TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
                end_date TEXT NOT NULL,
                amount REAL NOT NULL DEFAULT 4.99,
                status TEXT NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'CANCELLED', 'EXPIRED'))
            )
            """
        );
    }

    private List<String> seedStatements() {
        return List.of(
            """
            INSERT OR IGNORE INTO users (username, password_hash, role, is_premium)
            VALUES ('parent_demo', 'demo123', 'PARENT', 0)
            """,
            """
            INSERT OR IGNORE INTO users (username, password_hash, role, is_premium)
            VALUES ('teacher_demo', 'demo123', 'TEACHER', 1)
            """,
            """
            INSERT OR IGNORE INTO child_profiles
            (adult_owner_id, display_name, age, avatar, login_username, password_hash, score, level)
            SELECT u.id, 'Emma', 10, 'avatar_fille', 'emma', '1234', 450, 5
            FROM users u
            WHERE u.username = 'parent_demo'
            """,
            """
            INSERT INTO missions (title, description, icon_key, points, is_premium, is_custom, is_active)
            SELECT 'Eteindre les lumieres', 'Eteindre les lumieres inutiles a la maison.', 'sun', 10, 0, 0, 1
            WHERE NOT EXISTS (SELECT 1 FROM missions WHERE title = 'Eteindre les lumieres')
            """,
            """
            INSERT INTO missions (title, description, icon_key, points, is_premium, is_custom, is_active)
            SELECT 'Economiser l''eau', 'Fermer le robinet pendant le brossage des dents.', 'droplet', 15, 0, 0, 1
            WHERE NOT EXISTS (SELECT 1 FROM missions WHERE title = 'Economiser l''eau')
            """,
            """
            INSERT INTO missions (title, description, icon_key, points, is_premium, is_custom, is_active)
            SELECT 'Planter une graine', 'Planter une graine dans un pot et suivre sa croissance.', 'leaf', 25, 1, 0, 1
            WHERE NOT EXISTS (SELECT 1 FROM missions WHERE title = 'Planter une graine')
            """,
            """
            INSERT INTO missions (title, description, icon_key, points, is_premium, is_custom, is_active)
            SELECT 'Trier le papier', 'Mettre les papiers propres dans la bonne poubelle de tri.', 'recycle', 10, 0, 0, 1
            WHERE NOT EXISTS (SELECT 1 FROM missions WHERE title = 'Trier le papier')
            """,
            """
            INSERT INTO missions (title, description, icon_key, points, is_premium, is_custom, is_active)
            SELECT 'Utiliser une gourde', 'Remplacer une bouteille jetable par une gourde reutilisable.', 'droplet', 15, 0, 0, 1
            WHERE NOT EXISTS (SELECT 1 FROM missions WHERE title = 'Utiliser une gourde')
            """,
            """
            INSERT INTO missions (title, description, icon_key, points, is_premium, is_custom, is_active)
            SELECT 'Ramasser un dechet', 'Ramasser un petit dechet et le jeter dans la bonne poubelle.', 'recycle', 15, 0, 0, 1
            WHERE NOT EXISTS (SELECT 1 FROM missions WHERE title = 'Ramasser un dechet')
            """,
            """
            INSERT INTO missions (title, description, icon_key, points, is_premium, is_custom, is_active)
            SELECT 'Limiter le papier', 'Utiliser le verso d''une feuille avant d''en prendre une nouvelle.', 'leaf', 10, 0, 0, 1
            WHERE NOT EXISTS (SELECT 1 FROM missions WHERE title = 'Limiter le papier')
            """,
            """
            INSERT INTO missions (title, description, icon_key, points, is_premium, is_custom, is_active)
            SELECT 'Debrancher un chargeur', 'Debrancher un chargeur inutilise pour economiser l''energie.', 'sun', 10, 0, 0, 1
            WHERE NOT EXISTS (SELECT 1 FROM missions WHERE title = 'Debrancher un chargeur')
            """,
            """
            INSERT INTO missions (title, description, icon_key, points, is_premium, is_custom, is_active)
            SELECT 'Douche courte', 'Prendre une douche plus courte que d''habitude.', 'droplet', 20, 0, 0, 1
            WHERE NOT EXISTS (SELECT 1 FROM missions WHERE title = 'Douche courte')
            """,
            """
            INSERT INTO missions (title, description, icon_key, points, is_premium, is_custom, is_active)
            SELECT 'Lumiere naturelle', 'Utiliser la lumiere du jour au lieu d''allumer une lampe.', 'sun', 10, 0, 0, 1
            WHERE NOT EXISTS (SELECT 1 FROM missions WHERE title = 'Lumiere naturelle')
            """,
            """
            INSERT INTO missions (title, description, icon_key, points, is_premium, is_custom, is_active)
            SELECT 'Gouter sans emballage', 'Choisir un gouter avec peu ou pas d''emballage jetable.', 'leaf', 15, 0, 0, 1
            WHERE NOT EXISTS (SELECT 1 FROM missions WHERE title = 'Gouter sans emballage')
            """,
            """
            INSERT INTO missions (title, description, icon_key, points, is_premium, is_custom, is_active)
            SELECT 'Defi compost', 'Mettre un dechet organique autorise au compost.', 'seedling', 20, 1, 0, 1
            WHERE NOT EXISTS (SELECT 1 FROM missions WHERE title = 'Defi compost')
            """,
            """
            INSERT INTO missions (title, description, icon_key, points, is_premium, is_custom, is_active)
            SELECT 'Carnet eco', 'Noter trois gestes ecologiques faits aujourd''hui.', 'leaf', 25, 1, 0, 1
            WHERE NOT EXISTS (SELECT 1 FROM missions WHERE title = 'Carnet eco')
            """,
            """
            INSERT INTO missions (title, description, icon_key, points, is_premium, is_custom, is_active)
            SELECT 'Inspection energie', 'Verifier avec un adulte qu''aucun appareil inutile ne reste allume.', 'sun', 25, 1, 0, 1
            WHERE NOT EXISTS (SELECT 1 FROM missions WHERE title = 'Inspection energie')
            """,
            """
            INSERT INTO missions (title, description, icon_key, points, is_premium, is_custom, is_active)
            SELECT 'Mini collecte', 'Organiser une petite collecte de recyclage a la maison ou en classe.', 'recycle', 30, 1, 0, 1
            WHERE NOT EXISTS (SELECT 1 FROM missions WHERE title = 'Mini collecte')
            """,
            """
            INSERT INTO missions (title, description, icon_key, points, is_premium, is_custom, is_active)
            SELECT 'Arrosage malin', 'Arroser une plante au bon moment avec une quantite raisonnable.', 'droplet', 25, 1, 0, 1
            WHERE NOT EXISTS (SELECT 1 FROM missions WHERE title = 'Arrosage malin')
            """,
            """
            INSERT INTO missions (title, description, icon_key, points, is_premium, is_custom, is_active)
            SELECT 'Defi transport doux', 'Faire un trajet court a pied, a velo ou en transport partage.', 'wind', 30, 1, 0, 1
            WHERE NOT EXISTS (SELECT 1 FROM missions WHERE title = 'Defi transport doux')
            """,
            """
            INSERT INTO missions (title, description, icon_key, points, is_premium, is_custom, is_active)
            SELECT 'Ambassadeur eco', 'Expliquer un geste ecologique a quelqu''un autour de toi.', 'seedling', 30, 1, 0, 1
            WHERE NOT EXISTS (SELECT 1 FROM missions WHERE title = 'Ambassadeur eco')
            """,
            """
            INSERT INTO missions (title, description, icon_key, points, is_premium, is_custom, is_active)
            SELECT 'Recette anti-gaspi', 'Aider a utiliser un reste alimentaire au lieu de le jeter.', 'leaf', 30, 1, 0, 1
            WHERE NOT EXISTS (SELECT 1 FROM missions WHERE title = 'Recette anti-gaspi')
            """,
            """
            INSERT INTO quizzes (title, description, is_premium, is_custom, is_active)
            SELECT 'Quiz ecologie de base', 'Questions essentielles sur les gestes eco-citoyens.', 0, 0, 1
            WHERE NOT EXISTS (SELECT 1 FROM quizzes WHERE title = 'Quiz ecologie de base')
            """,
            """
            INSERT INTO quiz_questions (quiz_id, question_text, question_order)
            SELECT q.id, 'Quel geste economise le plus d''eau a la maison ?', 1
            FROM quizzes q
            WHERE q.title = 'Quiz ecologie de base'
              AND NOT EXISTS (SELECT 1 FROM quiz_questions qq WHERE qq.quiz_id = q.id AND qq.question_order = 1)
            """,
            """
            INSERT INTO quiz_answers (question_id, answer_text, is_correct, answer_order)
            SELECT qq.id, 'Fermer le robinet pendant le brossage', 1, 1
            FROM quiz_questions qq
            JOIN quizzes q ON q.id = qq.quiz_id
            WHERE q.title = 'Quiz ecologie de base' AND qq.question_order = 1
              AND NOT EXISTS (SELECT 1 FROM quiz_answers qa WHERE qa.question_id = qq.id AND qa.answer_order = 1)
            """,
            """
            INSERT INTO quiz_answers (question_id, answer_text, is_correct, answer_order)
            SELECT qq.id, 'Laisser l''eau couler en continu', 0, 2
            FROM quiz_questions qq
            JOIN quizzes q ON q.id = qq.quiz_id
            WHERE q.title = 'Quiz ecologie de base' AND qq.question_order = 1
              AND NOT EXISTS (SELECT 1 FROM quiz_answers qa WHERE qa.question_id = qq.id AND qa.answer_order = 2)
            """,
            """
            INSERT INTO quiz_answers (question_id, answer_text, is_correct, answer_order)
            SELECT qq.id, 'Prendre un bain chaque jour', 0, 3
            FROM quiz_questions qq
            JOIN quizzes q ON q.id = qq.quiz_id
            WHERE q.title = 'Quiz ecologie de base' AND qq.question_order = 1
              AND NOT EXISTS (SELECT 1 FROM quiz_answers qa WHERE qa.question_id = qq.id AND qa.answer_order = 3)
            """,
            """
            INSERT INTO quiz_answers (question_id, answer_text, is_correct, answer_order)
            SELECT qq.id, 'Laver la voiture tous les jours', 0, 4
            FROM quiz_questions qq
            JOIN quizzes q ON q.id = qq.quiz_id
            WHERE q.title = 'Quiz ecologie de base' AND qq.question_order = 1
              AND NOT EXISTS (SELECT 1 FROM quiz_answers qa WHERE qa.question_id = qq.id AND qa.answer_order = 4)
            """,
            """
            INSERT INTO quiz_questions (quiz_id, question_text, question_order)
            SELECT q.id, 'Quelle energie est renouvelable ?', 2
            FROM quizzes q
            WHERE q.title = 'Quiz ecologie de base'
              AND NOT EXISTS (SELECT 1 FROM quiz_questions qq WHERE qq.quiz_id = q.id AND qq.question_order = 2)
            """,
            """
            INSERT INTO quiz_answers (question_id, answer_text, is_correct, answer_order)
            SELECT qq.id, 'Le charbon', 0, 1
            FROM quiz_questions qq
            JOIN quizzes q ON q.id = qq.quiz_id
            WHERE q.title = 'Quiz ecologie de base' AND qq.question_order = 2
              AND NOT EXISTS (SELECT 1 FROM quiz_answers qa WHERE qa.question_id = qq.id AND qa.answer_order = 1)
            """,
            """
            INSERT INTO quiz_answers (question_id, answer_text, is_correct, answer_order)
            SELECT qq.id, 'Le petrole', 0, 2
            FROM quiz_questions qq
            JOIN quizzes q ON q.id = qq.quiz_id
            WHERE q.title = 'Quiz ecologie de base' AND qq.question_order = 2
              AND NOT EXISTS (SELECT 1 FROM quiz_answers qa WHERE qa.question_id = qq.id AND qa.answer_order = 2)
            """,
            """
            INSERT INTO quiz_answers (question_id, answer_text, is_correct, answer_order)
            SELECT qq.id, 'L''energie solaire', 1, 3
            FROM quiz_questions qq
            JOIN quizzes q ON q.id = qq.quiz_id
            WHERE q.title = 'Quiz ecologie de base' AND qq.question_order = 2
              AND NOT EXISTS (SELECT 1 FROM quiz_answers qa WHERE qa.question_id = qq.id AND qa.answer_order = 3)
            """,
            """
            INSERT INTO quiz_answers (question_id, answer_text, is_correct, answer_order)
            SELECT qq.id, 'Le gaz naturel', 0, 4
            FROM quiz_questions qq
            JOIN quizzes q ON q.id = qq.quiz_id
            WHERE q.title = 'Quiz ecologie de base' AND qq.question_order = 2
              AND NOT EXISTS (SELECT 1 FROM quiz_answers qa WHERE qa.question_id = qq.id AND qa.answer_order = 4)
            """,
            """
            INSERT INTO quiz_questions (quiz_id, question_text, question_order)
            SELECT q.id, 'Que signifie recycler ?', 3
            FROM quizzes q
            WHERE q.title = 'Quiz ecologie de base'
              AND NOT EXISTS (SELECT 1 FROM quiz_questions qq WHERE qq.quiz_id = q.id AND qq.question_order = 3)
            """,
            """
            INSERT INTO quiz_answers (question_id, answer_text, is_correct, answer_order)
            SELECT qq.id, 'Jeter les dechets dans la nature', 0, 1
            FROM quiz_questions qq
            JOIN quizzes q ON q.id = qq.quiz_id
            WHERE q.title = 'Quiz ecologie de base' AND qq.question_order = 3
              AND NOT EXISTS (SELECT 1 FROM quiz_answers qa WHERE qa.question_id = qq.id AND qa.answer_order = 1)
            """,
            """
            INSERT INTO quiz_answers (question_id, answer_text, is_correct, answer_order)
            SELECT qq.id, 'Transformer les dechets en nouveaux produits', 1, 2
            FROM quiz_questions qq
            JOIN quizzes q ON q.id = qq.quiz_id
            WHERE q.title = 'Quiz ecologie de base' AND qq.question_order = 3
              AND NOT EXISTS (SELECT 1 FROM quiz_answers qa WHERE qa.question_id = qq.id AND qa.answer_order = 2)
            """,
            """
            INSERT INTO quiz_answers (question_id, answer_text, is_correct, answer_order)
            SELECT qq.id, 'Bruler les dechets', 0, 3
            FROM quiz_questions qq
            JOIN quizzes q ON q.id = qq.quiz_id
            WHERE q.title = 'Quiz ecologie de base' AND qq.question_order = 3
              AND NOT EXISTS (SELECT 1 FROM quiz_answers qa WHERE qa.question_id = qq.id AND qa.answer_order = 3)
            """,
            """
            INSERT INTO quiz_answers (question_id, answer_text, is_correct, answer_order)
            SELECT qq.id, 'Acheter plus de produits', 0, 4
            FROM quiz_questions qq
            JOIN quizzes q ON q.id = qq.quiz_id
            WHERE q.title = 'Quiz ecologie de base' AND qq.question_order = 3
              AND NOT EXISTS (SELECT 1 FROM quiz_answers qa WHERE qa.question_id = qq.id AND qa.answer_order = 4)
            """,
            """
            INSERT INTO quiz_questions (quiz_id, question_text, question_order)
            SELECT q.id, 'Quel transport pollue le moins ?', 4
            FROM quizzes q
            WHERE q.title = 'Quiz ecologie de base'
              AND NOT EXISTS (SELECT 1 FROM quiz_questions qq WHERE qq.quiz_id = q.id AND qq.question_order = 4)
            """,
            """
            INSERT INTO quiz_answers (question_id, answer_text, is_correct, answer_order)
            SELECT qq.id, 'La voiture individuelle', 0, 1
            FROM quiz_questions qq
            JOIN quizzes q ON q.id = qq.quiz_id
            WHERE q.title = 'Quiz ecologie de base' AND qq.question_order = 4
              AND NOT EXISTS (SELECT 1 FROM quiz_answers qa WHERE qa.question_id = qq.id AND qa.answer_order = 1)
            """,
            """
            INSERT INTO quiz_answers (question_id, answer_text, is_correct, answer_order)
            SELECT qq.id, 'L''avion', 0, 2
            FROM quiz_questions qq
            JOIN quizzes q ON q.id = qq.quiz_id
            WHERE q.title = 'Quiz ecologie de base' AND qq.question_order = 4
              AND NOT EXISTS (SELECT 1 FROM quiz_answers qa WHERE qa.question_id = qq.id AND qa.answer_order = 2)
            """,
            """
            INSERT INTO quiz_answers (question_id, answer_text, is_correct, answer_order)
            SELECT qq.id, 'Le velo', 1, 3
            FROM quiz_questions qq
            JOIN quizzes q ON q.id = qq.quiz_id
            WHERE q.title = 'Quiz ecologie de base' AND qq.question_order = 4
              AND NOT EXISTS (SELECT 1 FROM quiz_answers qa WHERE qa.question_id = qq.id AND qa.answer_order = 3)
            """,
            """
            INSERT INTO quiz_answers (question_id, answer_text, is_correct, answer_order)
            SELECT qq.id, 'Le bateau a moteur', 0, 4
            FROM quiz_questions qq
            JOIN quizzes q ON q.id = qq.quiz_id
            WHERE q.title = 'Quiz ecologie de base' AND qq.question_order = 4
              AND NOT EXISTS (SELECT 1 FROM quiz_answers qa WHERE qa.question_id = qq.id AND qa.answer_order = 4)
            """,
            """
            INSERT INTO mini_games (title, description, icon_key, points, is_premium, is_active)
            SELECT 'Tri des dechets', 'Apprendre a trier correctement les dechets.', 'recycle', 30, 1, 1
            WHERE NOT EXISTS (SELECT 1 FROM mini_games WHERE title = 'Tri des dechets')
            """,
            """
            INSERT INTO mini_games (title, description, icon_key, points, is_premium, is_active)
            SELECT 'Economie d''eau', 'Identifier les bons gestes pour economiser l''eau.', 'droplet', 25, 1, 1
            WHERE NOT EXISTS (SELECT 1 FROM mini_games WHERE title = 'Economie d''eau')
            """,
            """
            INSERT INTO badges (name, description, icon, is_custom, is_active)
            SELECT 'Eco Debutant', 'Premier pas dans les missions eco.', 'badge_seed_1', 0, 1
            WHERE NOT EXISTS (SELECT 1 FROM badges WHERE name = 'Eco Debutant')
            """,
            """
            INSERT INTO badges (name, description, icon, is_custom, is_active)
            SELECT 'Badge niveau 1', 'Debloque automatiquement au niveau 1.', 'badge_seed', 0, 1
            WHERE NOT EXISTS (SELECT 1 FROM badges WHERE name = 'Badge niveau 1')
            """,
            """
            INSERT INTO badges (name, description, icon, is_custom, is_active)
            SELECT 'Badge niveau 5', 'Debloque automatiquement au niveau 5.', 'badge_star', 0, 1
            WHERE NOT EXISTS (SELECT 1 FROM badges WHERE name = 'Badge niveau 5')
            """,
            """
            INSERT INTO badges (name, description, icon, is_custom, is_active)
            SELECT 'Badge niveau 10', 'Debloque automatiquement au niveau 10.', 'badge_medal', 0, 1
            WHERE NOT EXISTS (SELECT 1 FROM badges WHERE name = 'Badge niveau 10')
            """,
            """
            INSERT INTO badges (name, description, icon, is_custom, is_active)
            SELECT 'Badge niveau 20', 'Debloque automatiquement au niveau 20.', 'badge_trophy', 0, 1
            WHERE NOT EXISTS (SELECT 1 FROM badges WHERE name = 'Badge niveau 20')
            """,
            """
            INSERT OR IGNORE INTO mission_validations (mission_id, child_profile_id, status, requested_at)
            SELECT m.id, cp.id, 'NOT_COMPLETED', CURRENT_TIMESTAMP
            FROM missions m
            JOIN child_profiles cp ON cp.login_username = 'emma'
            WHERE NOT EXISTS (
                SELECT 1 FROM mission_validations mv
                WHERE mv.mission_id = m.id AND mv.child_profile_id = cp.id
            )
            """,
            """
            INSERT OR IGNORE INTO settings (owner_type, owner_id, notifications_missions, notifications_validation, notifications_ranking, privacy_mode, parental_control_enabled)
            SELECT 'USER', u.id, 1, 1, 0, 1, 1
            FROM users u
            WHERE NOT EXISTS (SELECT 1 FROM settings s WHERE s.owner_type = 'USER' AND s.owner_id = u.id)
            """,
            """
            INSERT OR IGNORE INTO settings (owner_type, owner_id, notifications_missions, notifications_validation, notifications_ranking, privacy_mode, parental_control_enabled)
            SELECT 'CHILD', cp.id, 1, 1, 0, 1, 1
            FROM child_profiles cp
            WHERE NOT EXISTS (SELECT 1 FROM settings s WHERE s.owner_type = 'CHILD' AND s.owner_id = cp.id)
            """,
            """
            INSERT INTO statistics_snapshots (child_profile_id, total_score, level, missions_completed, quizzes_completed, mini_games_played)
            SELECT cp.id, cp.score, cp.level, 0, 0, 0
            FROM child_profiles cp
            WHERE cp.login_username = 'emma'
              AND NOT EXISTS (SELECT 1 FROM statistics_snapshots ss WHERE ss.child_profile_id = cp.id)
            """
        );
    }
}

package com.learneco.app.db;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class InitialiseurBaseDonnees {
    private final GestionnaireConnexion connectionManager;

    public InitialiseurBaseDonnees(GestionnaireConnexion connectionManager) {
        this.connectionManager = connectionManager;
    }

    public void initialize() {
        try (Connection connection = connectionManager.getConnection();
             Statement requete = connection.createStatement()) {
            requete.execute("PRAGMA foreign_keys = ON");
            for (String sql : schemaStatements()) {
                requete.execute(sql);
            }
            for (String sql : seedStatements()) {
                requete.execute(sql);
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Impossible d'initialiser la base SQLite.", exception);
        }
    }

    private List<String> schemaStatements() {
        // Les noms de tables, colonnes et valeurs persistées restent en anglais :
        // ils sont déjà liés au fichier SQLite existant et aux requêtes JDBC.
        // Les renommer ici sans migration de données serait risqué.
        return List.of(
            """
            -- Table des comptes adultes : parents et enseignants.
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
            -- Profils enfants rattachés à un compte adulte.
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
            -- Catalogue des missions écologiques disponibles.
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
            -- Etat de validation d'une mission pour un enfant.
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
            -- Catalogue des quiz standard ou personnalisés.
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
            -- Questions associées à un quiz.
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
            -- Réponses possibles d'une question, avec indicateur de bonne réponse.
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
            -- Tentatives de quiz terminées par les enfants.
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
            -- Catalogue des mini-jeux réellement affichables dans l'application.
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
            -- Historique des parties de mini-jeux terminées.
            CREATE TABLE IF NOT EXISTS mini_game_attempts (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                mini_game_id INTEGER NOT NULL,
                child_profile_id INTEGER NOT NULL,
                score INTEGER NOT NULL CHECK (score >= 0),
                max_score INTEGER NOT NULL CHECK (max_score > 0),
                points_awarded INTEGER NOT NULL CHECK (points_awarded >= 0),
                won INTEGER NOT NULL DEFAULT 0 CHECK (won IN (0, 1)),
                attempted_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (mini_game_id) REFERENCES mini_games(id) ON DELETE CASCADE,
                FOREIGN KEY (child_profile_id) REFERENCES child_profiles(id) ON DELETE CASCADE
            )
            """,
            """
            -- Badges disponibles, automatiques ou personnalisés.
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
            -- Association entre un enfant et les badges qu'il a gagnés.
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
            -- Snapshots statistiques conservés pour l'historique et les exports.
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
            -- Préférences utilisateur ou enfant.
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
            -- Abonnements premium des comptes adultes.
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
        List<String> statements = new ArrayList<>(List.of(
            """
            -- Compte parent de démonstration.
            INSERT OR IGNORE INTO users (username, password_hash, role, is_premium)
            VALUES ('parent_demo', 'demo123', 'PARENT', 0)
            """,
            """
            -- Compte enseignant de démonstration, déjà premium.
            INSERT OR IGNORE INTO users (username, password_hash, role, is_premium)
            VALUES ('teacher_demo', 'demo123', 'TEACHER', 1)
            """,
            """
            -- Profil enfant de démonstration rattaché au parent.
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
            -- Désactive les anciens mini-jeux non jouables pour éviter les faux boutons.
            UPDATE mini_games
            SET is_active = 0
            WHERE title NOT IN ('Calcul eco express', 'Memoire eco')
            """,
            """
            -- Premier mini-jeu jouable : calcul rapide.
            INSERT INTO mini_games (title, description, icon_key, points, is_premium, is_active)
            SELECT 'Calcul eco express', 'Repondre a 5 calculs rapides pour aider une mission ecologique.', 'puzzle', 50, 0, 1
            WHERE NOT EXISTS (SELECT 1 FROM mini_games WHERE title = 'Calcul eco express')
            """,
            """
            -- Deuxième mini-jeu jouable : mémoire de paires.
            INSERT INTO mini_games (title, description, icon_key, points, is_premium, is_active)
            SELECT 'Memoire eco', 'Retrouver les paires de cartes ecologiques avant la fin des essais.', 'leaf', 60, 0, 1
            WHERE NOT EXISTS (SELECT 1 FROM mini_games WHERE title = 'Memoire eco')
            """,
            """
            -- Maintient les caractéristiques du mini-jeu de calcul si la ligne existe déjà.
            UPDATE mini_games
            SET description = 'Repondre a 5 calculs rapides pour aider une mission ecologique.',
                icon_key = 'puzzle',
                points = 50,
                is_premium = 0,
                is_active = 1
            WHERE title = 'Calcul eco express'
            """,
            """
            -- Maintient les caractéristiques du mini-jeu mémoire si la ligne existe déjà.
            UPDATE mini_games
            SET description = 'Retrouver les paires de cartes ecologiques avant la fin des essais.',
                icon_key = 'leaf',
                points = 60,
                is_premium = 0,
                is_active = 1
            WHERE title = 'Memoire eco'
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
        ));
        statements.addAll(seedQuiz(ecoGestesQuiz()));
        statements.addAll(seedQuiz(recyclageQuiz()));
        statements.addAll(seedQuiz(energieClimatQuiz()));
        return statements;
    }

    /**
     * Génère les requêtes de seed d'un quiz complet.
     * Les INSERT sont idempotents pour ne pas dupliquer les questions au redémarrage.
     */
    private List<String> seedQuiz(SeedQuiz quiz) {
        List<String> statements = new ArrayList<>();
        statements.add("""
            INSERT INTO quizzes (title, description, is_premium, is_custom, is_active)
            SELECT '%s', '%s', %d, 0, 1
            WHERE NOT EXISTS (SELECT 1 FROM quizzes WHERE title = '%s')
            """.formatted(sql(quiz.titre()), sql(quiz.description()), quiz.premium() ? 1 : 0, sql(quiz.titre())));

        for (int questionIndex = 0; questionIndex < quiz.questions().size(); questionIndex++) {
            SeedQuestion question = quiz.questions().get(questionIndex);
            int order = questionIndex + 1;
            statements.add("""
                INSERT INTO quiz_questions (quiz_id, question_text, question_order)
                SELECT q.id, '%s', %d
                FROM quizzes q
                WHERE q.title = '%s'
                  AND NOT EXISTS (SELECT 1 FROM quiz_questions qq WHERE qq.quiz_id = q.id AND qq.question_order = %d)
                """.formatted(sql(question.text()), order, sql(quiz.titre()), order));

            for (int answerIndex = 0; answerIndex < question.answers().size(); answerIndex++) {
                SeedAnswer answer = question.answers().get(answerIndex);
                int ordreReponse = answerIndex + 1;
                statements.add("""
                    INSERT INTO quiz_answers (question_id, answer_text, is_correct, answer_order)
                    SELECT qq.id, '%s', %d, %d
                    FROM quiz_questions qq
                    JOIN quizzes q ON q.id = qq.quiz_id
                    WHERE q.title = '%s' AND qq.question_order = %d
                      AND NOT EXISTS (SELECT 1 FROM quiz_answers qa WHERE qa.question_id = qq.id AND qa.answer_order = %d)
                    """.formatted(sql(answer.text()), answer.correcte() ? 1 : 0, ordreReponse, sql(quiz.titre()), order, ordreReponse));
            }
        }
        return statements;
    }

    private SeedQuiz ecoGestesQuiz() {
        return new SeedQuiz("Quiz gestes eco quotidiens", "10 questions sur les habitudes ecologiques a la maison.", false, List.of(
            q("Quel geste reduit la consommation d'eau ?", a("Fermer le robinet en se brossant les dents", true), a("Laisser couler l'eau", false), a("Prendre un bain long", false), a("Arroser en plein soleil", false)),
            q("Que faire avec une lumiere inutile ?", a("L'eteindre", true), a("La laisser allumee", false), a("Allumer une autre lampe", false), a("Ouvrir le frigo", false)),
            q("Quel objet evite les bouteilles jetables ?", a("Une gourde reutilisable", true), a("Un sac plastique", false), a("Une paille jetable", false), a("Un emballage individuel", false)),
            q("Quel geste limite le gaspillage alimentaire ?", a("Servir une petite portion puis se resservir", true), a("Jeter les restes propres", false), a("Acheter sans liste", false), a("Oublier les dates", false)),
            q("Que peut-on faire avec une feuille imprimee d'un seul cote ?", a("Utiliser le verso en brouillon", true), a("La jeter tout de suite", false), a("La plastifier", false), a("La mouiller", false)),
            q("Quel mode de transport est doux pour un court trajet ?", a("Marcher", true), a("Prendre l'avion", false), a("Faire tourner le moteur a l'arret", false), a("Utiliser seul une voiture pour 200 metres", false)),
            q("Quand debrancher un chargeur ?", a("Quand il ne sert pas", true), a("Jamais", false), a("Seulement s'il est neuf", false), a("Quand la lumiere est eteinte", false)),
            q("Quel geste aide les plantes sans gaspiller l'eau ?", a("Arroser le matin ou le soir", true), a("Arroser en plein midi", false), a("Arroser le trottoir", false), a("Utiliser de l'eau sale dangereuse", false)),
            q("Pourquoi fermer une porte en hiver ?", a("Pour garder la chaleur", true), a("Pour gaspiller du chauffage", false), a("Pour eteindre le soleil", false), a("Pour empecher le tri", false)),
            q("Quel choix reduit les emballages ?", a("Un gouter en boite reutilisable", true), a("Trois sachets jetables", false), a("Des produits suremballes", false), a("Une bouteille plastique chaque jour", false))
        ));
    }

    private SeedQuiz recyclageQuiz() {
        return new SeedQuiz("Quiz tri et recyclage", "10 questions pour reconnaitre les bons gestes de tri.", false, List.of(
            q("Que signifie recycler ?", a("Transformer des dechets en nouveaux produits", true), a("Jeter dehors", false), a("Tout melanger", false), a("Bruler a la maison", false)),
            q("Ou mettre une bouteille plastique vide selon les consignes locales ?", a("Dans le bac de tri", true), a("Dans la nature", false), a("Dans l'evier", false), a("Sous le lit", false)),
            q("Pourquoi faut-il vider les emballages avant le tri ?", a("Pour eviter de salir les autres dechets recyclables", true), a("Pour les rendre plus lourds", false), a("Pour attirer les insectes", false), a("Pour changer leur couleur", false)),
            q("Quel objet est souvent recyclable ?", a("Une canette en metal", true), a("Un mouchoir sale", false), a("Un chewing-gum", false), a("Un reste de soupe", false)),
            q("Que faire si on hesite sur une consigne de tri ?", a("Verifier les consignes de sa ville", true), a("Tout jeter au hasard", false), a("Mettre dans les toilettes", false), a("Cacher le dechet", false)),
            q("Quel dechet va souvent au compost quand il est accepte ?", a("Une epluchure de fruit", true), a("Une pile", false), a("Du verre casse", false), a("Un cable electrique", false)),
            q("Pourquoi separer le verre ?", a("Il se recycle dans une filiere adaptee", true), a("Il devient du papier", false), a("Il disparait tout seul", false), a("Il nettoie les poubelles", false)),
            q("Quel geste reduit les dechets avant meme de trier ?", a("Reutiliser un objet", true), a("Acheter plus d'emballages", false), a("Jeter un objet reparable", false), a("Imprimer inutilement", false)),
            q("Ou deposer une pile usagee ?", a("Dans un point de collecte adapte", true), a("Dans le bac alimentaire", false), a("Dans le lavabo", false), a("Dans un pot de fleur", false)),
            q("Quel est le meilleur reflexe avec un jouet encore utilisable ?", a("Le donner ou le reparer", true), a("Le jeter directement", false), a("Le casser", false), a("Le mouiller", false))
        ));
    }

    private SeedQuiz energieClimatQuiz() {
        return new SeedQuiz("Quiz energie et climat", "10 questions sur l'energie, le climat et les renouvelables.", true, List.of(
            q("Quelle source d'energie est renouvelable ?", a("Le soleil", true), a("Le charbon", false), a("Le petrole", false), a("Le gaz fossile", false)),
            q("Que mesure la consommation electrique ?", a("L'energie utilisee par les appareils", true), a("La taille d'une fenetre", false), a("La couleur des murs", false), a("Le poids des nuages", false)),
            q("Quel appareil consomme moins quand on l'eteint vraiment ?", a("Une console en veille", true), a("Un livre papier", false), a("Une plante", false), a("Un crayon", false)),
            q("Quel geste aide a economiser le chauffage ?", a("Mettre un pull avant d'augmenter la temperature", true), a("Ouvrir les fenetres longtemps en chauffant", false), a("Chauffer une piece vide", false), a("Bloquer les radiateurs", false)),
            q("Quel gaz est souvent lie au rechauffement climatique ?", a("Le dioxyde de carbone", true), a("La vapeur magique", false), a("Le parfum", false), a("L'helium d'un ballon uniquement", false)),
            q("Pourquoi planter des arbres peut aider ?", a("Ils stockent du carbone et abritent la biodiversite", true), a("Ils fabriquent du plastique", false), a("Ils eteignent les ampoules", false), a("Ils remplacent le tri", false)),
            q("Quel usage economise l'energie en ete ?", a("Fermer les volets pendant les heures chaudes", true), a("Laisser la climatisation a fond porte ouverte", false), a("Allumer toutes les lampes", false), a("Faire tourner le four vide", false)),
            q("Quel transport emet souvent peu de CO2 par personne en ville ?", a("Le tramway", true), a("La voiture seule pour chaque trajet", false), a("L'avion pour traverser la ville", false), a("Le moteur allume a l'arret", false)),
            q("Pourquoi isoler une maison ?", a("Pour garder la chaleur ou la fraicheur plus longtemps", true), a("Pour gaspiller l'energie", false), a("Pour empecher la lumiere du jour", false), a("Pour casser les murs", false)),
            q("Quel comportement aide le climat au quotidien ?", a("Acheter seulement ce dont on a besoin", true), a("Jeter les objets neufs", false), a("Multiplier les trajets inutiles", false), a("Laisser les appareils allumes", false))
        ));
    }

    private SeedQuestion q(String text, SeedAnswer... answers) {
        return new SeedQuestion(text, List.of(answers));
    }

    private SeedAnswer a(String text, boolean correcte) {
        return new SeedAnswer(text, correcte);
    }

    private String sql(String valeur) {
        return valeur.replace("'", "''");
    }

    private record SeedQuiz(String titre, String description, boolean premium, List<SeedQuestion> questions) {}
    private record SeedQuestion(String text, List<SeedAnswer> answers) {}
    private record SeedAnswer(String text, boolean correcte) {}
}

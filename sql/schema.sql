-- Squelette : schema PostgreSQL
-- createdb appdb  &&  psql -d appdb -f sql/schema.sql

DROP TABLE IF EXISTS utilisateur, patient, exemple CASCADE;

-- Module Patient : etat civil ; l'id est l'identifiant unique (QR code -> /patient/{id})
CREATE TABLE patient (
    id             SERIAL PRIMARY KEY,
    nom            VARCHAR(100) NOT NULL,
    prenom         VARCHAR(100) NOT NULL,
    date_naissance DATE,
    lieu_naissance VARCHAR(100),
    sexe           CHAR(1)      NOT NULL CHECK (sexe IN ('M','F')),
    telephone      VARCHAR(30),
    adresse        VARCHAR(200)
);

-- Obligatoire pour le login (mot_de_passe = SHA-256 hexadecimal)
-- role : ADMIN, USER, MEDECIN, PATIENT (voir util/Roles.java)
-- patient_id : pour un compte PATIENT, la fiche patient qui lui appartient
CREATE TABLE utilisateur (
    id           SERIAL PRIMARY KEY,
    login        VARCHAR(50)  NOT NULL UNIQUE,
    mot_de_passe VARCHAR(64)  NOT NULL,
    nom          VARCHAR(100) NOT NULL,
    role         VARCHAR(20)  NOT NULL,
    patient_id   INT REFERENCES patient(id) ON DELETE CASCADE
);

-- Table d'exemple : a dupliquer / renommer pour chaque module
CREATE TABLE exemple (
    id          SERIAL PRIMARY KEY,
    nom         VARCHAR(100) NOT NULL,
    description TEXT,
    quantite    INT  NOT NULL DEFAULT 0,
    date_ajout  DATE NOT NULL DEFAULT CURRENT_DATE,
    fichier     VARCHAR(200)
);

INSERT INTO patient (nom, prenom, date_naissance, lieu_naissance, sexe, telephone, adresse) VALUES
 ('RAKOTO', 'Jean',  '1990-05-12', 'Antananarivo', 'M', '034 00 000 01', 'Antananarivo'),
 ('RASOA',  'Marie', '1985-11-03', 'Antsirabe',    'F', '034 00 000 02', 'Antsirabe');

-- Comptes de depart :
--   medecin / medecin123   (MEDECIN : gere tous les patients)
--   patient1 / patient123  (PATIENT : voit seulement la fiche du patient 1)
--   admin / admin123       (ADMIN : modules de demonstration)
--   user / user123         (USER)
INSERT INTO utilisateur (login, mot_de_passe, nom, role, patient_id) VALUES
 ('admin',    encode(sha256(convert_to('admin123','UTF8')),'hex'),   'Administrateur', 'ADMIN',   NULL),
 ('user',     encode(sha256(convert_to('user123','UTF8')),'hex'),    'Utilisateur',    'USER',    NULL),
 ('medecin',  encode(sha256(convert_to('medecin123','UTF8')),'hex'), 'Dr Randria',     'MEDECIN', NULL),
 ('patient1', encode(sha256(convert_to('patient123','UTF8')),'hex'), 'Jean RAKOTO',    'PATIENT', 1);

INSERT INTO exemple (nom, description, quantite) VALUES
 ('Premier element', 'Exemple de ligne', 3),
 ('Second element',  'Autre exemple',    7);

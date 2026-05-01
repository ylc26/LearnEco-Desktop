package com.learneco.app.service;

import com.learneco.app.dao.ParametresDao;
import com.learneco.app.model.Parametres;
import com.learneco.app.model.Utilisateur;
import com.learneco.app.model.enums.TypeProprietaireParametres;

public class ServiceParametres {
    private final ParametresDao settingsDao;

    public ServiceParametres(ParametresDao settingsDao) {
        this.settingsDao = settingsDao;
    }

    public Parametres getForUser(Utilisateur utilisateur) {
        return settingsDao.findByOwner(TypeProprietaireParametres.utilisateur, utilisateur.getId())
            .orElseGet(() -> defaultForUser(utilisateur.getId()));
    }

    public Parametres getForChild(long idProfilEnfant) {
        return settingsDao.findByOwner(TypeProprietaireParametres.CHILD, idProfilEnfant)
            .orElseGet(() -> defaultForChild(idProfilEnfant));
    }

    public void save(Parametres settings) {
        settingsDao.upsert(settings);
    }

    private Parametres defaultForUser(long userId) {
        return new Parametres(0L, TypeProprietaireParametres.utilisateur, userId, true, true, false, true, true);
    }

    private Parametres defaultForChild(long idProfilEnfant) {
        return new Parametres(0L, TypeProprietaireParametres.CHILD, idProfilEnfant, true, true, false, true, true);
    }
}

package com.hms.services;

import com.hms.data.CsvDataManager;
import com.hms.model.Referral;
import java.util.List;

public class ReferralManager {
    private static ReferralManager instance;
    private List<Referral> referrals;
    private CsvDataManager dataManager; 

    private ReferralManager() {
        this.dataManager = new CsvDataManager();
        // load initial state
        this.referrals = dataManager.loadReferrals();
    }

    public static synchronized ReferralManager getInstance() {
        if (instance == null) {
            instance = new ReferralManager();
        }
        return instance;
    }

    public List<Referral> getAllReferrals() {
        // reload to ensure data consistency across users
        this.referrals = dataManager.loadReferrals();
        return referrals;
    }

    public void addReferral(Referral r) {
        this.referrals.add(r);
        // persist state immediately
        dataManager.writeAllReferrals(this.referrals);
        System.out.println("ReferralManager: Saved referral " + r.getReferralId());
    }
}
package org.datarize.show_reservation.domain;

public enum CardCompany {
    SHINHAN(true),
    KB(true),
    WOORI(true),
    OTHER(false);

    private final boolean partnerCard;

    CardCompany(final boolean partnerCard) {
        this.partnerCard = partnerCard;
    }

    public boolean isPartnerCard() {
        return partnerCard;
    }
}

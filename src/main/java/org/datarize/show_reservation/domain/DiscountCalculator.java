package org.datarize.show_reservation.domain;

public class DiscountCalculator {

    private static final double EARLY_BIRD_DISCOUNT_RATE = 0.10;
    private static final double YOUTH_DISCOUNT_RATE = 0.20;
    private static final double CARD_DISCOUNT_RATE = 0.05;

    private final int originalPrice;
    private final boolean earlyBirdEligible;
    private final boolean youthEligible;
    private final boolean cardDiscountEligible;

    private int earlyBirdDiscountAmount;
    private int youthDiscountAmount;
    private int cardDiscountAmount;
    private int finalPrice;

    public DiscountCalculator(final int originalPrice, final boolean earlyBirdEligible,
        final boolean youthEligible, final boolean cardDiscountEligible) {
        this.originalPrice = originalPrice;
        this.earlyBirdEligible = earlyBirdEligible;
        this.youthEligible = youthEligible;
        this.cardDiscountEligible = cardDiscountEligible;
        calculate();
    }

    private void calculate() {
        // 1단계: 조조/청소년 할인 적용 (원가 기준 각각 계산 후 합산 차감)
        earlyBirdDiscountAmount = earlyBirdEligible
            ? (int) (originalPrice * EARLY_BIRD_DISCOUNT_RATE)
            : 0;

        youthDiscountAmount = youthEligible
            ? (int) (originalPrice * YOUTH_DISCOUNT_RATE)
            : 0;

        int intermediatePrice = originalPrice - earlyBirdDiscountAmount - youthDiscountAmount;

        // 2단계: 카드사 할인 적용 (중간금액 기준)
        cardDiscountAmount = cardDiscountEligible
            ? (int) (intermediatePrice * CARD_DISCOUNT_RATE)
            : 0;

        finalPrice = intermediatePrice - cardDiscountAmount;
    }

    public int getEarlyBirdDiscountAmount() {
        return earlyBirdDiscountAmount;
    }

    public int getYouthDiscountAmount() {
        return youthDiscountAmount;
    }

    public int getCardDiscountAmount() {
        return cardDiscountAmount;
    }

    public int getFinalPrice() {
        return finalPrice;
    }
}

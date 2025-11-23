package store.view;

import store.domain.common.Money;

public class OutputView {

    private static final String DIVIDER = "==============================";
    private static final String DONATION_MESSAGE_FORMAT = "사회 공헌(기부) 누적 금액: %,d원";

    public void printDonationTotal(Money donationAmount) {
        System.out.println();
        System.out.println(DIVIDER);
        System.out.println(String.format(DONATION_MESSAGE_FORMAT, donationAmount.getAmount()));
        System.out.println(DIVIDER);
        System.out.println();
    }
}
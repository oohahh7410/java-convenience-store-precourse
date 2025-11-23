package store.controller;

import store.domain.common.Money;
import store.domain.common.Quantity;
import store.domain.product.Product;
import store.repository.DonationRepository;
import store.service.disposal.DisposalService;
import store.view.OutputView;

public class DisposalController {

    private final DisposalService disposalService;
    private final DonationRepository donationRepository;
    private final OutputView outputView;

    public DisposalController(DisposalService disposalService,
                              DonationRepository donationRepository,
                              OutputView outputView) {
        this.disposalService = disposalService;
        this.donationRepository = donationRepository;
        this.outputView = outputView;
    }

    public void dispose(Product product, Quantity quantity) {
        disposalService.dispose(product, quantity);
        Money totalDonation = donationRepository.getTotalDonation();
        outputView.printDonationTotal(totalDonation);
    }
}

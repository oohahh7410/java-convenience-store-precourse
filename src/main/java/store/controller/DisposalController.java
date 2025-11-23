package store.controller;

import store.domain.common.Money;
import store.domain.common.Quantity;
import store.domain.inventory.Inventory;
import store.domain.product.Product;
import store.repository.DonationRepository;
import store.service.disposal.DisposalService;
import store.view.InputView;
import store.view.OutputView;

public class DisposalController {

    private final DisposalService disposalService;
    private final DonationRepository donationRepository;
    private final OutputView outputView;
    private final InputView inputView;
    private final Inventory inventory;

    public DisposalController(DisposalService disposalService,
                              DonationRepository donationRepository,
                              OutputView outputView,
                              InputView inputView,
                              Inventory inventory) {
        this.disposalService = disposalService;
        this.donationRepository = donationRepository;
        this.outputView = outputView;
        this.inputView = inputView;
        this.inventory = inventory;
    }

    public void run() {
        try {
            processInputAndExecute();
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private void processInputAndExecute() {
        String productName = inputView.readDisposalProductName();
        Product product = inventory.getProduct(productName);

        int quantityValue = inputView.readDisposalQuantity();
        Quantity quantity = new Quantity(quantityValue);

        dispose(product, quantity);
    }

    public void dispose(Product product, Quantity quantity) {
        disposalService.dispose(product, quantity);
        Money totalDonation = donationRepository.getTotalDonation();
        outputView.printDonationTotal(totalDonation);
    }
}
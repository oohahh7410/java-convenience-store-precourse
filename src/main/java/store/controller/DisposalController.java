package store.controller;

import store.domain.common.Quantity;
import store.domain.inventory.Inventory;
import store.domain.product.Product;
import store.repository.DisposalRepository;
import store.repository.DonationRepository;
import store.service.disposal.DisposalService;
import store.view.InputView;
import store.view.OutputView;

public class DisposalController {

    private final DisposalService disposalService;
    private final DonationRepository donationRepository;
    private final DisposalRepository disposalRepository;
    private final OutputView outputView;
    private final InputView inputView;
    private final Inventory inventory;

    public DisposalController(DisposalService disposalService,
                              DonationRepository donationRepository,
                              DisposalRepository disposalRepository,
                              OutputView outputView,
                              InputView inputView,
                              Inventory inventory) {
        this.disposalService = disposalService;
        this.donationRepository = donationRepository;
        this.disposalRepository = disposalRepository;
        this.outputView = outputView;
        this.inputView = inputView;
        this.inventory = inventory;
    }

    public void run() {
        while (true) {
            outputView.printDisposalList(disposalRepository.findAll());

            boolean register = inputView.readYesNo("폐기 상품을 등록하시겠습니까?");
            if (!register) {
                break;
            }

            String name = inputView.readDisposalProductName();
            int quantityValue = inputView.readDisposalQuantity();

            Product product = inventory.getProduct(name);
            Quantity quantity = new Quantity(quantityValue);

            disposalService.dispose(product, quantity);

            System.out.println("[안내] 폐기 등록이 완료되었습니다.");
        }
    }
}

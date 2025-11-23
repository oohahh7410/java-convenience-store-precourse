package store;

import store.controller.DisposalController;
import store.domain.common.Money;
import store.domain.common.Quantity;
import store.domain.inventory.Inventory;
import store.domain.inventory.Stock;
import store.domain.product.Product;
import store.repository.DonationRepository;
import store.service.disposal.DisposalService;
import store.view.InputView;
import store.view.OutputView;

import java.util.Map;

public class Application {

    public static void main(String[] args) {
        Product cola = new Product("콜라", new Money(1_000));
        Inventory inventory = new Inventory(
                Map.of(cola, new Stock(new Quantity(100)))
        );

        DonationRepository donationRepository = new DonationRepository();
        DisposalService disposalService = new DisposalService(inventory, donationRepository);

        InputView inputView = new InputView();
        OutputView outputView = new OutputView();

        DisposalController disposalController = new DisposalController(
                disposalService,
                donationRepository,
                outputView,
                inputView,
                inventory
        );

        disposalController.run();
    }
}

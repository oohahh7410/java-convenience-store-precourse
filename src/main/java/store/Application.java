package store;

import camp.nextstep.edu.missionutils.Console;
import store.controller.CheckoutController;
import store.controller.DisposalController;
import store.controller.EventController;
import store.domain.common.Money;
import store.domain.common.Quantity;
import store.domain.event.DemandEvent;
import store.domain.inventory.Inventory;
import store.domain.inventory.Stock;
import store.domain.product.Product;
import store.domain.promotion.Promotion;
import store.domain.promotion.PromotionCatalog;
import store.domain.promotion.PromotionGroupId;
import store.infrastructure.ProductDto;
import store.infrastructure.ProductLoader;
import store.repository.DisposalRepository;
import store.repository.DemandEventRepository;
import store.repository.DonationRepository;
import store.service.checkout.CartRequestParser;
import store.service.checkout.CheckoutService;
import store.service.disposal.DisposalService;
import store.service.storage.StorageService;
import store.view.InputView;
import store.view.OutputView;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Application {

    public static void main(String[] args) {
        try {
            Map<Product, Stock> stockMap = new LinkedHashMap<>();
            Map<Product, Promotion> promotionMap = new HashMap<>();

            loadData(stockMap, promotionMap);

            Inventory inventory = new Inventory(stockMap);
            PromotionCatalog promotionCatalog = new PromotionCatalog(promotionMap);
            DonationRepository donationRepository = new DonationRepository();
            DisposalRepository disposalRepository = new DisposalRepository();
            DemandEventRepository demandEventRepository = new DemandEventRepository();

            seedSampleEvents(demandEventRepository);

            StorageService storageService = new StorageService();
            CheckoutService checkoutService = new CheckoutService(inventory, promotionCatalog, storageService);
            CartRequestParser cartRequestParser = new CartRequestParser();

            InputView inputView = new InputView();
            OutputView outputView = new OutputView();

            CheckoutController checkoutController = new CheckoutController(
                    inputView,
                    outputView,
                    inventory,
                    checkoutService,
                    cartRequestParser,
                    promotionCatalog
            );

            DisposalService disposalService = new DisposalService(
                    inventory,
                    donationRepository,
                    disposalRepository
            );

            DisposalController disposalController = new DisposalController(
                    disposalService,
                    donationRepository,
                    disposalRepository,
                    outputView,
                    inputView,
                    inventory
            );

            EventController eventController = new EventController(
                    demandEventRepository,
                    inputView,
                    outputView
            );

            LocalDate tomorrow = LocalDate.now().plusDays(1);
            List<DemandEvent> tomorrowEvents = demandEventRepository.findByDate(tomorrow);
            outputView.printDemandAlerts(tomorrowEvents);

            while (true) {
                outputView.printMainHeader(
                        donationRepository.getTotalChainDonation(),
                        donationRepository.getStoreDonation()
                );

                String command = inputView.readMainCommand();

                if ("폐기".equals(command)) {
                    disposalController.run();
                    continue;
                }
                if ("이벤트".equals(command)) {
                    eventController.run();
                    continue;
                }
                if ("종료".equals(command)) {
                    System.out.println("W 편의점을 종료합니다. 이용해 주셔서 감사합니다.");
                    break;
                }

                checkoutController.run();
            }

        } catch (Exception e) {
            System.out.println("[ERROR] 프로그램 실행 중 문제가 발생했습니다: " + e.getMessage());
        } finally {
            Console.close();
        }
    }

    private static void loadData(Map<Product, Stock> stockMap, Map<Product, Promotion> promotionMap) throws IOException {
        Path path = Paths.get("src/main/resources/products.md");
        String content = Files.readString(path);

        ProductLoader loader = new ProductLoader();
        List<ProductDto> dtos = loader.parse(content);

        LocalDate startDate = LocalDate.of(2024, 1, 1);
        LocalDate endDate = LocalDate.of(2030, 12, 31);

        PromotionGroupId drinkGroup = new PromotionGroupId("DRINK_1+1");
        PromotionGroupId ramenGroup = new PromotionGroupId("RAMEN_2+1");
        PromotionGroupId snackGroup = new PromotionGroupId("SNACK_2+1");

        Promotion drinkOnePlusOne = new Promotion(
                "1+1 행사", new Quantity(1), new Quantity(1), startDate, endDate, drinkGroup
        );
        Promotion ramenTwoPlusOne = new Promotion(
                "라면 2+1 행사", new Quantity(2), new Quantity(1), startDate, endDate, ramenGroup
        );
        Promotion snackTwoPlusOne = new Promotion(
                "과자 2+1 행사", new Quantity(2), new Quantity(1), startDate, endDate, snackGroup
        );

        Set<String> ramenNames = Set.of("매운라면", "치즈라면", "짜장라면");
        Set<String> snackNames = Set.of("새우칩", "감자칩", "양파칩", "오징어칩", "먹태칩");
        Set<String> drinkNames = Set.of("콜라", "사이다", "오렌지주스", "이온음료", "파인애플주스", "사과주스");

        for (ProductDto dto : dtos) {
            Product product = new Product(
                    dto.getName(),
                    new Money(dto.getPrice()),
                    dto.getPromotionName()
            );
            Stock stock = new Stock(new Quantity(dto.getQuantity()));
            stockMap.put(product, stock);

            String promoName = dto.getPromotionName();
            if (promoName == null) {
                continue;
            }

            if ("1+1_EVENT".equals(promoName) && drinkNames.contains(dto.getName())) {
                promotionMap.put(product, drinkOnePlusOne);
            }

            if ("2+1_EVENT".equals(promoName)) {
                if (ramenNames.contains(dto.getName())) {
                    promotionMap.put(product, ramenTwoPlusOne);
                    continue;
                }
                if (snackNames.contains(dto.getName())) {
                    promotionMap.put(product, snackTwoPlusOne);
                }
            }
        }
    }

    private static void seedSampleEvents(DemandEventRepository repository) {
        LocalDate eventDate = LocalDate.now().plusDays(1);
        LocalDate notifyFromDate = eventDate; // 당일 알림 (나중에 -2일 같은 걸로 조정 가능)

        DemandEvent event = new DemandEvent(
                "손흥민 경기",
                eventDate,
                notifyFromDate,
                35,
                "손흥민 경기 있는 날 매출이 약 30% 이상 증가했던 날입니다."
        );
        repository.save(event);
    }
}



# 1 편의점 결제 시스템 Convenience Store Precourse

## 학습 목표
본 프로젝트는 객체지향 설계 원칙을 기반으로 기능을 구조적으로 나누고 각 도메인이 명확한 책임을 갖도록 구성하는 것을 목표로 합니다  
재고 결제 프로모션 보관 폐기 기부 수요 이벤트 등 현실적인 편의점 운영 요소를 소프트웨어 도메인으로 해석하여 구현하는 것을 중심으로 합니다  
테스트 주도 개발 방식을 통해 기능이 요구한 대로 동작하는지 지속적으로 검증하며 Red Green Refactor 사이클을 실제 기능 개발에 적용합니다  
기능 확장이 가능한 구조를 설계하여 향후 변화에도 유연하게 대응할 수 있는 아키텍처를 구축합니다

---

# 2 기능 개요

이 시스템은 단순 구매 결제를 넘어 실제 편의점이 운영되면서 발생하는 상황 전체를 모델링한 확장형 프로그램입니다  
구매 재고차감 프로모션 동작 증정 보관 폐기 기부 수요 이벤트 관리까지 포함된 구조로 현실 편의점 운영 흐름을 소프트웨어적으로 재현합니다  
도메인 간 결합을 낮추고 각 기능이 독립적인 책임을 수행하도록 구조화하여 유지보수성을 높였습니다

---

# 3 시스템 주요 기능

## 3.1 구매와 재고 차감
- 사용자가 입력한 상품과 수량을 기반으로 결제가 진행됩니다
- 재고가 즉시 차감됩니다
- 재고 부족 시 예외가 발생합니다

## 3.2 프로모션 할인 기능
- 1+1, 2+1 등 다양한 N+1 행사를 자동 적용합니다
- 같은 그룹이면 서로 다른 상품도 교차 적용됩니다
- 혜택 가능 수량보다 적게 가져온 경우 안내가 제공됩니다
- 재고 부족한 경우 가능한 범위까지만 혜택이 적용됩니다

## 3.3 증정품 보관 기능
- 프로모션으로 제공되는 무료 혜택을 즉시 수령하지 않고 보관할 수 있습니다
- 보관 데이터는 StorageRepository에서 관리됩니다
- 이후 영수증 출력 시 보관된 품목도 함께 표시됩니다

## 3.4 기부 기능
- 폐기된 상품의 본사 마진 일부가 자동으로 기부금으로 적립됩니다
- 고객이 포기한 무료 혜택 또한 기부금에 포함됩니다
- 점포별 기부금과 전체 기부금이 분리되어 관리됩니다

## 3.5 수요 이벤트 기능
- 특정 날짜의 이벤트와 매출 변동률 메모를 등록할 수 있습니다
- 이벤트일 기준 며칠 전부터 알림을 받을지 notifyFromDate로 지정할 수 있습니다
- 활성화된 이벤트만 메인 화면에 자동 출력됩니다

---

# 4 기술 설계 요약

## 4.1 도메인 주도 설계 기반 구조
- 결제 재고 기부 보관 폐기 프로모션 수요 이벤트 등 개별 영역을 도메인 단위로 분리했습니다
- 생성 시점 검증을 수행하는 Self Validation 구조를 사용해 데이터 무결성을 강화했습니다
- Money Quantity PromotionGroupId 등 값 객체(Value Object)를 사용해 원시값 오류를 방지하고 책임을 부여했습니다

## 4.2 프로모션 구조
- PromotionGroupId를 활용해 같은 가격대나 같은 행사 상품을 묶어 교차 할인할 수 있도록 설계했습니다
- PromotionPolicy 기반 설계를 적용해 정책을 확장하기 쉽도록 했습니다

## 4.3 재고 구조
- Inventory는 Product 기반으로 Stock을 저장하며 외부 데이터 변경을 허용하지 않습니다
- 재고 차감 및 검증은 Inventory와 Stock이 책임을 나누어 수행합니다

## 4.4 레이어 구조
controller view service domain repository 구조를 유지하며 책임을 엄격하게 분리했습니다
- controller는 흐름만 조율합니다
- service는 비즈니스 로직을 수행합니다
- domain은 핵심 계산과 검증을 담당합니다
- repository는 저장소 역할을 수행합니다
- view는 사용자 입출력을 담당합니다

---

# 5 주요 구현 목록

## 5.1 InputView
- 상품명 수량 가격 입력 처리
- 숫자 변환 실패 검증
- 공백 입력 검증
- 폐기 결제 이벤트 명령 입력 지원

## 5.2 OutputView
- 구매 목록 출력
- 영수증 출력
- 재고 및 프로모션 정보 출력
- 기부금 출력
- 보관 상품 출력
- 수요 이벤트 출력

## 5.3 Inventory
- Product와 Stock 관리
- 상품 이름 기반 조회 기능
- 재고 차감 로직
- 방어적 복사로 외부 변경 방지

## 5.4 Disposal 기능
- DisposalService에서 폐기 처리
- 폐기 시 재고 차감
- 폐기 금액 기반 기부금 계산
- DisposalRepository에 폐기 내역 저장
- 점포 및 전체 기부금 갱신

## 5.5 DonationRepository
- 점포 기부금과 전체 기부금을 따로 관리함

## 5.6 Checkout 기능
- CartRequestParser로 입력값 파싱
- 프로모션 적용
- 필요 시 증정품 보관
- CheckoutResult로 결과 전달
- 영수증 출력

## 5.7 수요 이벤트 기능
- 이벤트 정보 DemandEvent 생성
- 날짜 기반 조회
- notifyFromDate 기반 활성 이벤트 필터링
- 메인 화면에서 자동 알림

---

# 6 시스템 전체 흐름

## 6.1 폐기 흐름
InputView로 상품명 입력
InputView로 수량 입력
Inventory에서 Product 조회
Quantity 생성
DisposalService.dispose 호출
Inventory 재고 차감
DonationRepository 기부금 적립
OutputView로 누적 기부금 출력

shell
코드 복사

## 6.2 결제 흐름
사용자 구매 입력
CartRequestParser로 파싱
재고 차감
프로모션 계산
증정품 보관 여부 선택
CheckoutService가 총액 계산
CheckoutResult 생성
OutputView로 영수증 출력

shell
코드 복사

## 6.3 수요 이벤트 흐름
기존 이벤트 출력
신규 이벤트 등록 여부 선택
이름 날짜 변동률 메모 입력
알림 시작일 입력
DemandEventRepository 저장
메인 화면에서 활성 이벤트 출력

yaml
코드 복사

---

# 7 패키지 구조

```plaintext
store
├── Application.java
├── controller
│   ├── CheckoutController.java
│   ├── DisposalController.java
│   └── EventController.java
├── domain
│   ├── cart
│   ├── common
│   ├── inventory
│   ├── product
│   ├── promotion
│   ├── donation
│   ├── storage
│   └── demand
├── repository
│   ├── DonationRepository.java
│   ├── DisposalRepository.java
│   ├── DemandEventRepository.java
│   ├── StorageRepository.java
│   └── ProductRepository.java
├── service
│   ├── checkout
│   ├── disposal
│   ├── demand
│   └── storage
└── view
    ├── InputView.java
    └── OutputView.java
```

# 8 객체 설계 핵심

## 8.1 값 객체
Money Quantity PromotionGroupId 등은 원시값을 포장하여  
계산과 검증 책임을 값 자체가 갖도록 했습니다

## 8.2 도메인 중심 설계
정책 계산 로직은 서비스가 아닌 도메인이 수행합니다  
Promotion이 증정 수량 계산을 직접 담당합니다  
Inventory와 Stock이 재고 차감 책임을 갖습니다

## 8.3 계층 구조
핵심 로직은 service와 domain에서만 이루어지며  
controller는 흐름 조율에 집중하도록 설계되어 있습니다

---

# 9 프로젝트 개발 목표와 확장 가능 영역

이 프로젝트는 편의점 운영의 핵심 기능을 객체지향적으로 해석하고 구조화하는 것을 목표로 개발되었습니다  
결제 재고 관리 프로모션 폐기 기부 보관 수요 이벤트라는 복잡한 흐름을  
독립된 도메인으로 나누고 단일 책임 원칙에 맞게 설계하여  
확장성과 유지보수성을 높였습니다

또한 각 기능을 테스트 주도 개발 방식으로 구현하여  
변경이 잦은 기능에도 안정적으로 대응할 수 있는 기반을 만들었습니다

향후 확장 가능 영역
- 다양한 PromotionPolicy 추가
- Storage 보관 기능 고도화
- 수요 이벤트 자동 패턴 분석과 날씨 경기 데이터 기반 예측
- 외부 파일 DB 연동 등 저장소 교체

프로젝트의 구조 설계와 도메인 분리가 뚜렷하여  
추가 기능 요구에도 유연하게 대응할 수 있는 형태로 완성되었습니다

# 10 예외 처리 정책

본 프로젝트는 모든 예외를 IllegalArgumentException으로 통일하여 발생시키며  
모든 예외 메시지는 [ERROR]로 시작하도록 설계하였습니다

## 10.1 입력 예외 처리 원칙
- 잘못된 수량 입력은 Quantity 생성자 단계에서 검증합니다
- 존재하지 않는 상품 입력은 Inventory.getProduct에서 검증합니다
- 날짜 형식 오류는 EventController 입력 파싱 과정에서 검증합니다
- 재고 부족 시 Stock.deduct에서 즉시 예외를 던집니다
- 메뉴 명령어 입력 오류는 InputView.readMainCommand에서 검증합니다

## 10.2 예외 처리 흐름
사용자 입력
→ InputView 파싱
→ Domain 생성자 또는 Service에서 예외 발생
→ Controller에서 예외 catch
→ OutputView로 에러 메시지 출력
→ 기존 흐름으로 복귀해 재입력

markdown
코드 복사

## 10.3 예외 메시지 정책
- 모든 메시지는 [ERROR]로 시작합니다
- 메시지는 사용자의 재입력을 유도하는 수준으로 간결하게 작성합니다
- 도메인 규칙을 위반한 경우 원인을 직접 알려 줍니다

---

# 11 입력 및 출력 명세

## 11.1 입력 명세 InputView
- readMainCommand
    - 폐기, 이벤트, 종료, 기타(결제 진입) 중 하나를 받습니다
- readDisposalProductName
- readDisposalQuantity
- readEventName
- readEventDate
- readEventChangeRate
- readEventMemo
- readEventNotifyDays

## 11.2 출력 명세 OutputView
- printWelcome
- printMainHeader
- printReceipt
- printStoredItems
- printDonationTotal
- printDisposalList
- printDemandEventList
- printDemandEventSummary

## 11.3 텍스트 기반 UI 구조

명령 기반 CLI를 사용하며 화면은 다음 순서를 유지합니다  
```
수요 이벤트 알림
↓
기부금 헤더
↓
메인 명령 선택
↓
해당 기능 실행
↓
완료 후 메인 화면으로 복귀
```


---

# 12 테스트 전략 및 커버리지

본 프로젝트는 전체 기능을 TDD 기반으로 구성하였으며  
도메인 서비스 저장소 중심으로 테스트를 정밀하게 작성했습니다

## 12.1 도메인 테스트
- Money
- Quantity
- Product
- Stock
- Inventory
- Promotion
- PromotionCatalog
- StoredItem
- StoredItems
- GiftDecision
- Cart
- CartItem
- DemandEvent

각 도메인은 생성 검증 로직과 핵심 연산 검증 중심으로 작성했습니다

## 12.2 서비스 테스트
- CheckoutService
- StorageService
- DisposalService

시나리오 기반 테스트를 포함해 실제 사용 흐름과 동일하게 검증하였습니다

## 12.3 저장소 테스트
- DonationRepository
- DisposalRepository
- DemandEventRepository

상태가 올바로 누적되는지 반복 테스트를 수행합니다

## 12.4 인수 수준 테스트
- ProductLoader 파일 파싱
- CartRequestParser 문자열 파싱

## 12.5 테스트 커버리지 목표
- 도메인 100%
- 서비스 90% 이상
- 저장소 90% 이상

---

# 13 확장 가능성 및 구조적 장점

## 13.1 저장소 변경 용이
현재 Repository는 메모리 기반이지만  
interface를 도입하기 좋은 구조로 작성되어 있어  
파일 저장 DB 연동 캐싱 구조로 자연스럽게 확장할 수 있습니다

## 13.2 새로운 프로모션 정책 추가 용이
Promotion 객체는 다음 정보를 포함하므로  
Buy N Get M 외에도 몇 가지 정책으로 확장이 가능합니다
- 기간
- 기준 수량
- 증정 수량
- 그룹 ID

추가 정책 예
- 할인율 기반 할인
- 3+2, 5+1 등 다양한 조합
- 멤버십 보너스 행사

## 13.3 수요 이벤트 자동화 확장
DemandEvent는 현재 수동 입력 기반이지만  
추후 다음 기능을 얹기 쉽게 설계되어 있습니다
- 시즌별 자동 분석
- 판매 패턴 기반 자동 추천
- 축구 경기 일정 API 연동
- 날씨 API 연동 후 빅데이터 기반 예측

## 13.4 POS 시스템화 확장
현재 구조는 전체 POS 프로그램의 뼈대가 되는 형태이며  
아래 기능을 추가하면 실제 POS 시스템에 가까워집니다
- 캐셔 로그인
- 결제수단별 분기
- 판매기록 로그 저장
- 오전·오후 교대 단위 정산

---

# 14 시스템 제약 및 고려된 설계 의도

## 14.1 단일 책임 원칙
모든 클래스는 하나의 책임을 갖도록 설계되었습니다  
특히 도메인 객체는 계산과 검증에 집중하고  
서비스는 도메인 간 협력을 담당합니다

## 14.2 불변 데이터 우선
Money Quantity Product Promotion 등 대부분은 불변 객체입니다  
불변성을 유지함으로써  
경합 조건이나 상태 꼬임을 예방하고  
테스트 안정성을 높였습니다

## 14.3 입력의 관대함
입력 파싱은 공백 쉼표 하이픈 등 다양한 형식을 허용하도록  
CartRequestParser를 개선해 사용성을 높였습니다

## 14.4 편의점 현실 모델링
- 우유 두개 가져왔는데 1+1 행사가 2+1로 묶이는 상황
- 서로 다른 라면이 교차 할인되는 상황
- 무료 증정품을 당장 안 받고 보관하는 상황
- 폐기된 상품이 본사 정책에 따라 기부되는 구조
- 특정 날 특수 이벤트가 매출에 영향을 주는 구조

현실의 의사결정 패턴을 실제 코드로 재현하기 위해 이 구조를 선택했습니다

---

# 15 주요 기능 동작 예시

README만 보고는 실제로 어떻게 동작하는지 감이 잘 안 올 수 있기 때문에  
기부 폐기 수요 레이더 기능이 실제로 어떤 흐름으로 작동하는지  
간단한 콘솔 입출력 예시와 함께 구현 코드 일부를 정리했습니다

---

## 15.1 폐기와 기부 기능 동작 예시

### 15.1.1 콘솔 흐름 예시

프로그램을 실행하면 메인 화면에서 명령을 입력할 수 있습니다
```
======= W 편의점 =======
· W 전체 기부액: 0원
· 현 매장 기부 기여액: 0원
===== W 편의점 =====
명령을 입력해 주세요

'폐기' 입력 시 폐기 등록 모드로 전환됩니다

'이벤트' 입력 시 수요 이벤트 등록/목록 확인 모드로 전환됩니다

'종료' 입력 시 프로그램을 종료합니다

그 외 값을 입력하면 결제 모드로 이동합니다
====================
폐기
```

폐기 모드로 진입하면 현재까지 등록된 폐기 목록과 함께  
폐기 등록 여부를 먼저 물어봅니다
```
========== 폐기 목록 ==========
현재까지 등록된 폐기 내역이 없습니다
폐기 상품을 등록하시겠습니까 (Y/N)
Y
폐기할 상품명을 입력하세요
샌드위치
폐기할 수량을 입력하세요
2

[안내] 폐기 등록이 완료되었습니다
========== 폐기 목록 ==========
샌드위치 2개
폐기 상품을 등록하시겠습니까 (Y/N)
N
```
메인 화면으로 돌아오면 기부액이 갱신된 것을 확인할 수 있습니다
```
======= W 편의점 =======
· W 전체 기부액: 90원
· 현 매장 기부 기여액: 90원
```

여기서 90원은 다음과 같이 계산됩니다

- 샌드위치 가격 3000원
- 2개 폐기 → 6000원
- 본사 마진 30퍼센트 → 1800원
- 그 중 5퍼센트 기부 → 90원

이 로직은 DisposalService에서 처리합니다



### 15.1.2 관련 코드 예시 DisposalService

```java
public class DisposalService {

    private static final int HEAD_QUARTER_MARGIN_RATE = 30;
    private static final int DONATION_RATE = 5;

    private final Inventory inventory;
    private final DonationRepository donationRepository;
    private final DisposalRepository disposalRepository;

    public DisposalService(Inventory inventory,
                           DonationRepository donationRepository,
                           DisposalRepository disposalRepository) {
        if (inventory == null) {
            throw new IllegalArgumentException("[ERROR] 폐기 대상 재고 정보는 필수입니다");
        }
        if (donationRepository == null) {
            throw new IllegalArgumentException("[ERROR] 기부 저장소는 필수입니다");
        }
        if (disposalRepository == null) {
            throw new IllegalArgumentException("[ERROR] 폐기 저장소는 필수입니다");
        }
        this.inventory = inventory;
        this.donationRepository = donationRepository;
        this.disposalRepository = disposalRepository;
    }

    public void dispose(Product product, Quantity quantity) {
        validate(product, quantity);

        inventory.deduct(product, quantity);

        int disposalAmount = product.getPrice().getAmount() * quantity.getCount();
        int headQuarterMargin = disposalAmount * HEAD_QUARTER_MARGIN_RATE / 100;
        int donationAmount = headQuarterMargin * DONATION_RATE / 100;

        donationRepository.donate(new Money(donationAmount));
        disposalRepository.save(product.getName(), quantity);
    }

    private void validate(Product product, Quantity quantity) {
        if (product == null) {
            throw new IllegalArgumentException("[ERROR] 폐기 상품은 필수입니다");
        }
        if (quantity == null) {
            throw new IllegalArgumentException("[ERROR] 폐기 수량은 필수입니다");
        }
    }
}
```

## 15.2 메인 루프와 폐기 모드 전환 예시

### 15.2.1 메인 루프에서의 명령 분기

Application에서는 메인 루프에서 다음과 같이 명령을 분기합니다

```
while (true) {
    outputView.printMainHeader(
            donationRepository.getTotalChainDonation(),
            donationRepository.getStoreDonation()
    );

    String command = inputView.readMainCommand();

    if ("종료".equals(command)) {
        break;
    }

    if ("폐기".equals(command)) {
        disposalController.run();
        continue;
    }

    if ("이벤트".equals(command)) {
        eventController.run();
        continue;
    }

    checkoutController.run();
}
```
InputView는 메인 명령을 다음과 같이 읽습니다

```
public String readMainCommand() {
    System.out.println("===== W 편의점 =====");
    System.out.println("명령을 입력해 주세요");
    System.out.println(" - '폐기' 입력 시 폐기 등록 모드로 전환됩니다");
    System.out.println(" - '이벤트' 입력 시 수요 이벤트 등록/목록 확인 모드로 전환됩니다");
    System.out.println(" - '종료' 입력 시 프로그램을 종료합니다");
    System.out.println(" - 그 외 값을 입력하면 결제 모드로 이동합니다");
    System.out.println("====================");

    String input = Console.readLine();
    if (input == null || input.isBlank()) {
        throw new IllegalArgumentException("[ERROR] 명령은 비어 있을 수 없습니다");
    }
    return input.trim();
}
```
이 구조 덕분에 폐기 모드, 수요이벤트 모드, 결제 모드를 명확하게 구분해서 실행할 수 있습니다

## 15.3 수요 레이더 수요 이벤트 동작 예시

### 15.3.1 이벤트 등록 흐름 예시

메인 화면에서 이벤트 명령을 입력하면 수요 이벤트 모드로 전환됩니다

```
======= W 편의점 =======
· W 전체 기부액: 0원
· 현 매장 기부 기여액: 0원
=======================
===== W 편의점 =====
명령을 입력해 주세요
 - '폐기' 입력 시 폐기 등록 모드로 전환됩니다
 - '이벤트' 입력 시 수요 이벤트 등록/목록 확인 모드로 전환됩니다
 - '종료' 입력 시 프로그램을 종료합니다
 - 그 외 값을 입력하면 결제 모드로 이동합니다
====================
이벤트


===== 수요 레이더 알림 =====
현재 활성화된 수요 이벤트가 없습니다
========================
새로운 수요 이벤트를 등록하시겠습니까 (Y/N)
Y
수요 이벤트 이름을 입력하세요 (예: 손흥민 경기)
손흥민 경기
이벤트 날짜를 입력하세요 (예: 2025-11-25)
2025-11-25
해당 날의 매출 변화율을 입력하세요 (예: 30, -20)
35
이 날 매출이 달라진 이유를 메모로 남겨 주세요
손흥민 경기 있는 날 매출 30퍼 이상 증가
이벤트 며칠 전부터 알림을 받을까요 (예: 2)
2


===== 수요 이벤트 등록 완료 =====
이벤트: 손흥민 경기
날짜: 2025-11-25
예상 매출 변동: 35%
메모: 손흥민 경기 있는 날 매출 30퍼 이상 증가
알림 시작일: 2025-11-23
================================
새로운 수요 이벤트를 등록하시겠습니까 (Y/N)
N
이후 오늘 날짜가 2025-11-23 이후라면
프로그램 시작 시 다음과 같이 알림이 뜹니다


===== 수요 레이더 알림 =====
이벤트: 손흥민 경기
예상 매출 변동: 35%
메모: 손흥민 경기 있는 날 매출 30퍼 이상 증가
------------------------
========================
```

## 15.3.2 DemandEvent와 DemandEventRepository 구현 예시
```
public class DemandEvent {

    private final String name;
    private final LocalDate eventDate;
    private final LocalDate notifyFromDate;
    private final int changeRate;
    private final String note;

    public DemandEvent(String name,
                       LocalDate eventDate,
                       LocalDate notifyFromDate,
                       int changeRate,
                       String note) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("[ERROR] 이벤트 이름은 필수입니다");
        }
        if (eventDate == null) {
            throw new IllegalArgumentException("[ERROR] 이벤트 날짜는 필수입니다");
        }
        if (notifyFromDate == null) {
            throw new IllegalArgumentException("[ERROR] 알림 시작일은 필수입니다");
        }
        if (notifyFromDate.isAfter(eventDate)) {
            throw new IllegalArgumentException("[ERROR] 알림 시작일은 이벤트 날짜 이전이어야 합니다");
        }
        this.name = name;
        this.eventDate = eventDate;
        this.notifyFromDate = notifyFromDate;
        this.changeRate = changeRate;
        this.note = note;
    }

    public boolean isActiveOn(LocalDate date) {
        return (date.isEqual(notifyFromDate) || date.isAfter(notifyFromDate))
                && (date.isEqual(eventDate) || date.isBefore(eventDate));
    }

    public String getName() {
        return name;
    }

    public LocalDate getEventDate() {
        return eventDate;
    }

    public LocalDate getNotifyFromDate() {
        return notifyFromDate;
    }

    public int getChangeRate() {
        return changeRate;
    }

    public String getNote() {
        return note;
    }
}

public class DemandEventRepository {

    private final List<DemandEvent> events = new ArrayList<>();

    public void save(DemandEvent event) {
        if (event == null) {
            throw new IllegalArgumentException("[ERROR] 저장할 이벤트는 필수입니다");
        }
        events.add(event);
    }

    public List<DemandEvent> findActiveOn(LocalDate date) {
        return events.stream()
                .filter(event -> event.isActiveOn(date))
                .toList();
    }

    public List<DemandEvent> findAll() {
        return List.copyOf(events);
    }
}
```
### 15.3.3 수요 레이더 출력 예시 OutputView
```
public void printDemandRadar(List<DemandEvent> activeEvents) {
    System.out.println("===== 수요 레이더 알림 =====");
    if (activeEvents == null || activeEvents.isEmpty()) {
        System.out.println("현재 활성화된 수요 이벤트가 없습니다");
        System.out.println("========================");
        return;
    }

    for (DemandEvent event : activeEvents) {
        System.out.printf("이벤트: %s%n", event.getName());
        System.out.printf("예상 매출 변동: %d%%%n", event.getChangeRate());
        System.out.printf("메모: %s%n", event.getNote());
        System.out.println("------------------------");
    }
    System.out.println("========================");
}
```
이와 같이
폐기 기능은 재고와 기부금을 함께 갱신하고
수요 레이더는 날짜 조건에 따라 알림을 자동으로 노출하도록 설계되어 있습니다

# 16 마무리 및 회고

오픈 미션은 정해진 요구사항이 없는 만큼  
무엇을 만들지, 어떻게 확장할지, 어떤 구조를 선택할지 모두 스스로 결정해야 하는 과정이었습니다  
그래서 이번 프로젝트는 기능 구현을 넘어  
도메인을 정의하고 설계 난도를 한 단계씩 올려가며 실험하는 과정이었습니다

1주차와 3주차에서는 TDD를 거의 적용하지 못했고  
2주차에서도 TDD 적용 시도는 해보았지만 많이 미흡했습니다 
이번 미션에서는 완벽하진 않아도  
테스트를 먼저 작성하고, 최소 단위로 기능을 쌓고, 필요할 때 리팩터링하는 흐름을 의식적으로 지키려 노력했습니다  
테스트가 쌓일수록 구조가 안정되고 리팩터링이 편해지는 경험도 처음으로 확실히 느꼈습니다

특히 오픈 미션이기에 스스로 난도를 높이며 다음과 같은 영역을 설계했습니다
- 프로모션 교차 적용
- 증정품 보관소 구조
- 폐기 → 기부로 이어지는 계산 규칙
- 날짜 기반 활성화가 있는 수요 이벤트 시스템
- 입력 파싱과 예외 정책을 전면적으로 정비하는 작업

이 기능들은
“더 어려운 구조를 스스로 설정하고, 그 난도를 직접 해결해보자”라는 의도에서 추가한 실험이었습니다

이번 3주는 하나의 프로그램을 만드는 시간을 넘어  
스스로 문제를 정의하고  
설계 방향을 고민하고  
TDD로 흐름을 잡아보는 경험을 반복하며  
개발 방식 자체를 확장한 시간이었다고 느낍니다
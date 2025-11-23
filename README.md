# 편의점 결제 시스템 Convenience Store Precourse

## 학습 목표
- 객체지향 설계 원칙을 기반으로 도메인을 나누고 책임을 분리한다
- 재고 결제 프로모션 보관 기부 등 현실 시나리오를 도메인 모델로 해석한다
- TDD 기반 개발을 통해 요구사항을 검증 가능한 상태로 만든다
- Red Green Refactor 사이클을 실제 기능에 적용한다
- 확장형 아키텍처를 설계하여 기능 추가에 유연한 구조를 만든다

---

# 기능 개요

결제 프로모션 재고 관리 보관 기부 기능을 포함한 편의점 기반 시스템이다
단순 결제를 넘어서 실제 편의점 운영에 발생하는 상황을 기반으로 설계되었다

구매 재고 차감 프로모션 할인 무료 증정품 보관 일부 혜택 포기 기부금 누적 수요 분석의 흐름을 단계적으로 처리한다

---

# 시스템 주요 기능

## 1 구매와 재고 차감
- 사용자가 구매할 상품과 수량을 입력하면 장바구니와 결제가 진행된다
- 구매 즉시 재고에서 차감된다
- 재고 부족 시 예외 발생

---

## 2 프로모션 할인 기능
- 1+1 2+1 등 N+1 행사 자동 적용
- 서로 다른 상품이라도 같은 가격이면 교차 적용
- 혜택 가능 수량이 남았는데 덜 가져온 경우 안내
- 재고 부족으로 일부만 혜택 가능한 경우 안내

---

## 3 증정품 보관소 Keeping 기능
- 프로모션 무료 수량을 지금 받을지 보관할지 포기할지 선택
- 보관된 상품은 사용자 계정에 누적 저장된다고 가정한 세계관
- 보관은 도메인 스토리지 StorageRepository에 저장

---

## 4 기부 Donation 기능
- 폐기 상품이 발생하면 폐기금액의 일정 비율을 기부금으로 누적
- 고객이 포기한 무료 증정 혜택도 기부에 합산
- 누적 기부 금액은 OutputView에서 출력

---

## 5 수요 레이더 MVP
- 일별 판매량을 기록
- 전일 대비 이상치 감지
- 급등 급락 태그 저장

---

# 기술 설계 요약

## 도메인 주도 설계 DDD
- 결제 프로모션 재고 보관 기부 등 서로 다른 책임을 독립 패키지로 구성
- 도메인 객체가 스스로 책임을 갖도록 설계
- 값 객체 Money Quantity PromotionGroupId 등을 사용해 검증을 생성 단계에서 처리

## 확장 가능한 프로모션 구조
- PromotionPolicy 인터페이스로 정책 분리
- BuyXGetY 등 다양한 정책이 확장 가능
- 교차 프로모션을 위한 PromotionGroupId 적용

## 안정적인 재고 구조
- Inventory는 Product를 키로 Stock을 관리
- 방어적 복사와 불변 반환으로 외부 변경 불가
- 상품 이름으로 Product 조회 기능 제공

## 레이어드 아키텍처
- controller view service domain repository로 역할 분리
- 각 계층은 자신의 책임만 수행

---

# 현재 구현 현황

### ✔ InputView
상품명 수량 입력  
공백 입력 검증  
숫자 변환 실패 예외 처리

### ✔ OutputView
누적 기부금 출력  
구분선 포매팅

### ✔ Inventory
상품별 재고 저장  
재고 차감  
상품 이름으로 Product 조회  
방어적 복사  
존재하지 않는 상품 예외

### ✔ Disposal 기능
폐기 요청 처리  
폐기량에 따른 재고 차감  
기부금 누적  
DisposalController가 입력 조회 처리 출력까지 담당

### ✔ DonationRepository
기부금 누적 Money 객체로 관리

---

# 패키지 구조

```
store
├── Application
├── controller
│   └── DisposalController
├── service
│   └── disposal
├── repository
│   └── DonationRepository
├── domain
│   ├── common
│   ├── product
│   ├── inventory
│   ├── promotion
│   ├── storage
│   ├── donation
│   └── cart receipt demand (예정)
├── view
│   ├── InputView
│   └── OutputView
└── utils
     └── FileLoader Parser
```

---

# 전체 흐름 요약

## 1 폐기 Disposal 흐름

```
사용자 입력
→ InputView에서 상품명 입력
→ Inventory.getProduct로 Product 조회
→ InputView에서 폐기 수량 입력
→ Quantity 생성
→ DisposalService.dispose 실행
→ DonationRepository에 기부금 반영
→ OutputView에서 누적 기부금 출력
```

---

# 구현 기능 목록

## 입력 OutputView InputView
- [x] 폐기 상품명 입력
- [x] 폐기 수량 입력
- [x] 공백 입력 검증
- [x] 숫자 변환 검증
- [x] 누적 기부 금액 출력

---

## 재고 Inventory
- [x] 상품 재고 초기화
- [x] Product 기반 Stock 매핑
- [x] 재고 차감
- [x] 상품 이름으로 Product 조회
- [x] 방어적 복사
- [x] 존재하지 않는 상품 예외

---

## 기부 Donation
- [x] 기부 금액 Money로 누적
- [x] 폐기 수량 기반 기부 금액 계산
- [x] 증정품 포기 기부 가능 구조

---

## 폐기 Disposal
- [x] DisposalService에서 폐기 처리
- [x] Inventory 재고 차감 연동
- [x] DonationRepository 기부 누적
- [x] DisposalController가 전체 흐름 조율
- [x] 예외 메시지 출력

---

## 향후 구현 영역

### 프로모션
- [ ] N+1 정책 적용
- [ ] PromotionGroupId 기반 교차 증정
- [ ] 프로모션 미적용 수량 분리

### 보관소 Storage
- [ ] 증정품 보관 로직
- [ ] 보관소 조회
- [ ] 보관소 저장 Repository

### 결제 Checkout
- [ ] 장바구니 생성
- [ ] 가격 계산
- [ ] 영수증 출력

### 수요 레이더
- [ ] 판매량 집계
- [ ] 급등 급락 감지
- [ ] 원인 태그 기록

---

# 마무리

구조 확장성과 도메인 분리가 핵심 목표이며  
기능과 책임의 경계를 명확히 나누면서 우테코스러운 설계를 목표로 한다

현재는 폐기 Disposal 기능까지 완성한 상태이며  
다음 단계부터 본격적으로 결제 프로모션 보관소 수요 분석 기능을 순차적으로 확장할 예정이다
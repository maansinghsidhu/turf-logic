# TurfLogic — 잡초 식별기, N-P-K 비료 비율 다이얼 및 잔디 연감

**TurfLogic** (`com.northfield.turflogic`)은 Jetpack Compose와 Material 3로 구축된 100% 오프라인 안드로이드 농업 워크스테이션으로, 정확한 N-P-K 비료 살포량 계산, 연간 질소 예산 추적, `55°F` / `70°F` 발아 전 제초제 시기 파악, 한지형 및 난지형 잔디의 선택성 제초제 안전성 확인을 제공합니다.

## 주요 기능
- **인터랙티브 N-P-K 포대 비율 및 살포기 교정 다이얼**: 커스텀 Compose `Canvas` 회전 다이얼로 정확한 제품 중량(`lbs / 1,000 sq ft` 및 `kg / 100 m²`), 포대 수, 살포기 설정(Scotts, Echo, Lesco, EarthWay), 연간 질소 예산 상한선을 실시간 계산합니다.
- **55°F / 70°F 토양 온도 연감 및 12개월 캘린더**: 품종별 예고 높이, 봄철 바랭이 발아 전 경고(`55°F`), 가을철 새포아풀 트리거(`70°F`), `85°F+` 제초제 휘발성 차단 및 정제된 CSV 내보내기.
- **식물학적 잔디 키 및 잡초 제초제 안전성 매트릭스**: 엽설, 엽이, 엽아 회전 방식, 생장 습성에 따라 버뮤다, 조이시아, 세인트 오거스틴, 톨 페스큐, 켄터키 블루그래스, 페레니얼 라이그래스를 필터링하고 선택성 제초제 안전성 배지를 제공합니다.
- **네이티브 안드로이드 슈퍼파워**: Jetpack Glance 홈 화면 계절별 잔디 창 위젯 및 'Quick NPK Calc' 앱 바로 가기.
- **TurfLogic Pro (Google Play Billing v8)**: 권한이 필요 없는 안드로이드 포토 피커를 통한 Gemini 2.5 Flash 멀티모달 잡초 및 잔디 사진 식별, 무제한 다중 구역 추적, 브랜드 HOA PDF 영양 보고서, 선택적 Google 로그인 및 Cloud Firestore 동기화.

## 개인정보 보호 및 아키텍처
- **광고 없음 · 강제 회원가입 없음 · 민감한 권한 없음**
- 모든 핵심 계산기, 식물학적 키, 제초제 안전 규칙, 애플리케이션 로그는 100% 오프라인으로 실행됩니다.

## 소스 코드에서 빌드하기
```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

개발자: **Northfield Software LTD** (`maanindersinghsidhu@gmail.com`)。

# TurfLogic — Identificador de Ervas Daninhas, Seletor N-P-K e Almanaque do Relvado

**TurfLogic** (`com.northfield.turflogic`) é uma estação de trabalho agronómica para Android que funciona inteiramente offline, construída com Jetpack Compose e Material 3 para calcular taxas exatas de fertilizante N-P-K, monitorizar orçamentos anuais de azoto, agendar janelas de herbicidas de pré-emergência a `55°F` / `70°F` e verificar a segurança de herbicidas seletivos em relvados de estação fria e quente.

## Principais Funcionalidades
- **Seletor Interativo de Rácio de Saco N-P-K e Calibração de Espalhador**: Seletor rotativo personalizado `Canvas` do Compose que calcula o peso exato do produto (`lbs / 1,000 sq ft` e `kg / 100 m²`), contagem de sacos, definições de espalhador (Scotts, Echo, Lesco, EarthWay) e limites do orçamento anual de azoto em direto.
- **Almanaque de Temperatura do Solo de 55°F / 70°F e Calendário de 12 Meses**: Alturas de corte adaptadas a cultivares, alertas primaveris de pré-emergência de grama-sanguinária (`55°F`), acionadores outonais de Poa annua (`70°F`), bloqueios de volatilidade de herbicidas a `85°F+` e exportação CSV higienizada.
- **Chave Botânica de Relvados e Matriz de Segurança de Herbicidas**: Filtre Bermuda, Zoysia, St. Augustine, Tall Fescue, Kentucky Bluegrass e Perennial Ryegrass por lígula, aurícula, vernação e hábito de crescimento, além de emblemas de segurança de herbicidas seletivos.
- **Superpoderes Nativos do Android**: Widget Glance do Ecrã Inicial para Janelas Sazonais do Relvado e Atalho de Aplicação 'Quick NPK Calc'.
- **TurfLogic Pro (Google Play Billing v8)**: Identificação fotográfica multimodal de ervas daninhas e relva com Gemini 2.5 Flash através do seletor de fotos nativo sem permissões, monitorização ilimitada multi-zona, relatórios de nutrientes em PDF para HOA e sincronização opcional com Google Sign-In e Cloud Firestore.

## Privacidade e Arquitectura
- **Sem Anúncios · Sem Registo Obrigatório · Sem Permissões Sensíveis**
- Todas as calculadoras principais, chaves botânicas, regras de segurança de herbicidas e registos de aplicação funcionam 100% offline.

## Compilar a Partir do Código Fonte
```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

Desenvolvido por **Northfield Software LTD** (`maanindersinghsidhu@gmail.com`).

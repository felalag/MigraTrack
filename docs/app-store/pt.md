# App Store metadata: Portuguese (Brazil)

App Store Connect localization "Portuguese (Brazil)". The English source and the field limits are in [APP_STORE.md](../APP_STORE.md). The terms follow [LOCALIZATION_GLOSSARY.md](../LOCALIZATION_GLOSSARY.md): "crise" for attack and episode, "enxaqueca" for migraine. The counts were made with Python `len()` and `len(text.encode("utf-8"))` on December 25, 2026.

## App information

| Field | Value | Count | Limit |
|---|---|---|---|
| Name | MigraTrack: Migraine Diary | 26 characters | 30 characters |
| Subtitle | Enxaqueca: diário e relatórios | 30 characters | 30 characters |
| Privacy Policy URL | https://felalag.github.io/MigraTrack/privacy/ (the English page, plan section 4.2) | | |

## Version information

### Promotional text

152 characters of 170.

```text
Registre uma enxaqueca em segundos no iPhone ou no Apple Watch. Sem conta. Sem servidor. Sem análise de dados. Relatório PDF ou Excel para o seu médico.
```

### Description

2084 characters of 4000.

```text
Registre uma enxaqueca em segundos no iPhone ou no Apple Watch.
Sem conta. Sem servidor. Sem análise de dados. Os seus dados ficam com você.

O MigraTrack é um diário de enxaqueca e dor de cabeça feito para o momento em que uma crise começa. Quando a dor é forte, são necessárias menos etapas. Salve a crise agora e adicione os detalhes depois.

REGISTRO RÁPIDO
- iPhone: a sua intensidade habitual e os seus medicamentos habituais para a crise já vêm preenchidos em cada nova crise, por isso muitas vezes basta um toque.
- Apple Watch: toque na complicação "Nova crise" no mostrador, gire a Digital Crown para ajustar a intensidade e salve.
- Siri: diga "Registrar uma enxaqueca no MigraTrack" para registrar uma crise com a sua intensidade habitual.
- Tela Bloqueada: veja há quanto tempo a crise dura e encerre-a ali mesmo.

UM DIÁRIO COMPLETO
- Hora de início, intensidade da dor de 1 a 10, localização da dor, aura, sintomas, gatilhos e medicamentos.
- Registre uma crise de um dia anterior no calendário ou edite-a depois.
- Com a sua permissão, o MigraTrack lê o seu sono no app Saúde e mostra o sono da última noite no resumo. O MigraTrack não grava nada no app Saúde.

VEJA OS SEUS PADRÕES
- O resumo mostra os seus últimos 30 dias e a sua última crise.
- As análises mostram as crises por semana, mês, seis meses e ano, com um calendário do mês.

RELATÓRIOS PARA O SEU MÉDICO
- Exporte um relatório PDF ou um arquivo do Excel do período que escolher.
- Escolha o que o relatório inclui: medicamentos, aura e sintomas de alerta, gatilhos e gráficos da dor.
- Você decide quando compartilhar um relatório e com quem.

PRIVACIDADE DESDE O INÍCIO
- Sem conta, sem servidor, sem análises e sem publicidade.
- Os seus dados ficam no seu iPhone e no seu Apple Watch. Se você fizer backup do iPhone, o seu diário fará parte desse backup.
- Ajustes › Apagar todos os dados apaga tudo a qualquer momento.

O MigraTrack não é um dispositivo médico e não dá orientação médica. O app não identifica a causa das suas dores de cabeça. Fale com o seu médico antes de mudar o seu tratamento.
```

### Keywords

98 bytes in UTF-8 (94 characters) of 100 bytes. The name and the subtitle are searchable already, so the list does not repeat "enxaqueca", "diário" or "relatórios". "Migrânea" is the clinical word of the Brazilian ICHD-3.

```text
dor de cabeça,cefaleia,migrânea,crise,aura,gatilho,médico,relógio,registro,tensional,menstrual
```

### What's New

For the version that adds this localization:

```text
O MigraTrack agora está em português: app, relatórios PDF e Excel, Apple Watch e Siri.
```

## Siri

The description quotes the Siri phrase "Registrar uma enxaqueca no MigraTrack" from `iosApp/iosApp/AppShortcuts.xcstrings`. Siri speaks this language ([iOS feature availability](https://www.apple.com/ios/feature-availability/), Siri section, read on October 18, 2026). Check the phrase with Product › App Shortcuts Preview before the release.

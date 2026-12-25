# App Store metadata: Portuguese (Portugal)

App Store Connect localization "Portuguese (Portugal)". The English source and the field limits are in [APP_STORE.md](../APP_STORE.md). The terms follow [LOCALIZATION_GLOSSARY.md](../LOCALIZATION_GLOSSARY.md): "crise" for attack and episode, "enxaqueca" for migraine. The counts were made with Python `len()` and `len(text.encode("utf-8"))` on December 25, 2026.

European Portuguese text: "registe", "partilhe", "ficheiro", "Definições", "desencadeante".

## App information

| Field | Value | Count | Limit |
|---|---|---|---|
| Name | MigraTrack: Migraine Diary | 26 characters | 30 characters |
| Subtitle | Enxaqueca: diário e relatórios | 30 characters | 30 characters |
| Privacy Policy URL | https://felalag.github.io/MigraTrack/privacy/ (the English page, plan section 4.2) | | |

## Version information

### Promotional text

151 characters of 170.

```text
Registe uma enxaqueca em segundos no iPhone ou no Apple Watch. Sem conta. Sem servidor. Sem análise de dados. Relatório PDF ou Excel para o seu médico.
```

### Description

2121 characters of 4000.

```text
Registe uma enxaqueca em segundos no iPhone ou no Apple Watch.
Sem conta. Sem servidor. Sem análise de dados. Os seus dados ficam consigo.

O MigraTrack é um diário de enxaqueca e dor de cabeça feito para o momento em que uma crise começa. Quando a dor é forte, são precisos menos passos. Guarde a crise agora e adicione os detalhes mais tarde.

REGISTO RÁPIDO
- iPhone: a sua intensidade habitual e os seus medicamentos habituais para a crise já vêm preenchidos em cada nova crise, por isso muitas vezes basta um toque.
- Apple Watch: toque na complicação "Nova crise" no mostrador, rode a Digital Crown para ajustar a intensidade e guarde.
- Siri: diga "Registar uma enxaqueca no MigraTrack" para registar uma crise com a sua intensidade habitual.
- Ecrã bloqueado: veja há quanto tempo dura a crise e termine-a aí mesmo.

UM DIÁRIO COMPLETO
- Hora de início, intensidade da dor de 1 a 10, localização da dor, aura, sintomas, desencadeantes e medicamentos.
- Registe uma crise de um dia anterior no calendário ou edite-a depois.
- Com a sua autorização, o MigraTrack lê o seu sono na app Saúde e mostra o sono da última noite no resumo. O MigraTrack não escreve nada na app Saúde.

VEJA OS SEUS PADRÕES
- O resumo mostra os seus últimos 30 dias e a sua última crise.
- As análises mostram as crises por semana, mês, seis meses e ano, com um calendário do mês.

RELATÓRIOS PARA O SEU MÉDICO
- Exporte um relatório PDF ou um ficheiro do Excel do período que escolher.
- Escolha o que o relatório inclui: medicamentos, aura e sintomas de alerta, desencadeantes e gráficos da dor.
- O utilizador decide quando partilhar um relatório e com quem.

PRIVACIDADE DESDE O INÍCIO
- Sem conta, sem servidor, sem análises e sem publicidade.
- Os seus dados ficam no seu iPhone e no seu Apple Watch. Se fizer uma cópia de segurança do iPhone, o seu diário fará parte dessa cópia.
- Definições › Apagar todos os dados apaga tudo a qualquer momento.

O MigraTrack não é um dispositivo médico e não dá aconselhamento médico. A app não identifica a causa das suas dores de cabeça. Fale com o seu médico antes de alterar o seu tratamento.
```

### Keywords

99 bytes in UTF-8 (95 characters) of 100 bytes. The name and the subtitle are searchable already, so the list does not repeat "enxaqueca", "diário" or "relatórios".

```text
dor de cabeça,cefaleia,crise,aura,desencadeante,médico,relógio,registo,tensão,menstrual,sintoma
```

### What's New

For the version that adds this localization:

```text
O MigraTrack está agora em português europeu: app, relatórios PDF e Excel, Apple Watch e Siri.
```

## Siri

The description quotes the Siri phrase "Registar uma enxaqueca no MigraTrack" from `iosApp/iosApp/AppShortcuts.xcstrings`. Siri speaks this language ([iOS feature availability](https://www.apple.com/ios/feature-availability/), Siri section, read on October 18, 2026). Check the phrase with Product › App Shortcuts Preview before the release.

# Spring ApplicationEvents 
Spring’s **ApplicationEvents** maken het mogelijk om componenten losjes met elkaar te laten communiceren zonder directe afhankelijkheden.  
In plaats van dat één klasse een andere rechtstreeks aanroept, publiceert ze een *event* waarop andere onderdelen kunnen reageren als ze dat willen.  
Dit volgt het **publish–subscribe**-principe: één zendt uit, meerdere kunnen luisteren.

## Hoe zou ik Spring ApplicationEvents gebruiken om de architectuur van je applicatie te verbeteren? 

In de **Restaurant Service** zou ik me focussen op de functionele stappen: een restaurant openen, een menu bijwerken of openingsuren instellen.  
Zodra een actie succesvol is afgerond en de databasecommit geslaagd is, publiceert de service een domeingebeurtenis zoals bvb:
- `RestaurantRegistered` of `RestaurantOpened`  
- `OpeningHoursUpdated`  
- `MenuCreated` of `DishUpdated`

Hierdoor blijven services **gericht op hun eigen verantwoordelijkheid**, terwijl het systeem flexibel uitbreidbaar blijft.  
Dit sluit goed aan bij **Domain-Driven Design (DDD)** of microservices, waar *asynchroniciteit* en *losse koppeling* essentieel zijn.

## Verbeteringen voor de architectuur
Door deze event-gedreven aanpak:
- **verminder ik koppelingen** tussen services en componenten;  
- **is uitbreiden eenvoudiger**, want nieuwe functionaliteit vereist enkel een extra listener;  
- **wordt de foutafhandeling veiliger**, doordat alle side-effects na commit plaatsvinden;  
- **verhoog ik testbaarheid**, omdat producers en listeners afzonderlijk te testen zijn;  
- **kan ik beter schalen**, met een mix van synchrone en asynchrone verwerking.

## Voordelen

1. **Losse koppeling** — Event producers kennen hun consumers niet, wat uitbreidbaarheid en onderhoudbaarheid bevordert.  
2. **Betere testbaarheid** — Kernlogica is te testen zonder afhankelijk te zijn van externe systemen zoals e-mail of cache.  
3. **Schaalbaarheid en uitbreidbaarheid** — Nieuwe functionaliteit kan worden toegevoegd zonder bestaande code te wijzigen.  
4. **Heldere domeincommunicatie** — Events representeren betekenisvolle gebeurtenissen, wat de code begrijpelijker maakt.

## Nadelen

1. **Minder zichtbare flow** — De controleflow is impliciet; zonder goede logging of tracing is het moeilijk te volgen wat er gebeurt.  
2. **Complexere debugging** — Fouten in event-handlers kunnen stil optreden, zeker bij asynchrone verwerking.  
3. **Risico op overmatig gebruik** — Wanneer te veel events worden gebruikt, wordt het systeem diffuus en moeilijk te beheren.

## Conclusie

Spring ApplicationEvents verbeteren de **modulariteit** en **onderhoudbaarheid** van je applicatie door koppelingen tussen componenten te verbreken.  
Ze vereisen echter **discipline en observatie**: gebruik ze alleen waar ze semantisch zinvol zijn en voorzie in goede monitoring van de eventflow.


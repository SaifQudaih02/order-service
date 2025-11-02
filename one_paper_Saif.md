# One Pager – Inschatting van Velocity in Agile Software Management

## Context
Ik, Saif (Software Management) en Yousef (Developer), hebben samen gewerkt aan een project van zes weken: **Keep Dishes Going**, een project dat bestaat uit 3 microservices.  
We volgden de **Agile-methode** en verdeelden het project in drie sprints van telkens twee weken: **Sprint 0**, **Sprint 1** en **Sprint 2**.  
Vandaag, **02/11/2025**, is het einde van Sprint 2 en daarmee is het project afgerond.

## Werkwijze
```
Ons team werkte volledig volgens de Scrum-aanpak. Elke student kreeg een eigen user story toegewezen.
Zodra iemand aan een taak begon, werd de story op “Doing” gezet en werd er een nieuwe branch aangemaakt.
Na het afronden van de code werd de story op “Review” geplaatst.
De andere student controleerde dan de code, gaf eventueel feedback, en zodra alles in orde was,
werd de branch gemerged en de user story op “Closed” gezet.
We hebben bewust eerst de stories aangepakt die meer waarde en impact hadden voor het project,
zodat de kernfunctionaliteit vroeg klaar was.

```

## Velocity-inschatting
Omdat we met een klein team van twee werkten, hielden we de velocity vooral bij op basis van het aantal afgeronde user stories per sprint:

- **Sprint 0:**  
  In deze sprint hebben we de **setup** gebouwd voor de drie projecten en zijn we gestart met de implementatie van de **Restaurant Service**. Dit was vooral een technische opstartfase waarin we onze werkomgeving, repositories en basisarchitectuur opzetten.

- **Sprint 1:**  
  We hebben de **Restaurant Service** afgewerkt en zijn begonnen aan de **Order Service**.  
  In deze sprint implementeerden we ook **RabbitMQ** (voor event-communicatie tussen services) en **Keycloak** (voor authenticatie en security).

- **Sprint 2:**  
  In de laatste sprint maakten we de **Order Service** en **Delivery Service** af. Daarnaast implementeerden we de **Stripe-betalingsmethode** en zorgden we dat alle events correct werkten via RabbitMQ.  
  We besteedden ook extra aandacht aan de **beveiliging van de Order- en Restaurant-service**.

Onze velocity nam gaandeweg toe. In Sprint 0 lag het tempo lager vanwege voorbereidend werk, maar in Sprint 1 en 2 werkten we sneller en efficiënter door een beter proces en samenwerking.  
Alle user stories zijn afgerond, wat betekent dat we de geplande scope binnen de voorziene tijd hebben gehaald.

## Wat kon helpen bij een nauwkeurigere berekening?
* Als we meer data hadden bijgehouden, zoals:
```
Als we meer data hadden bijgehouden – zoals het aantal story points per taak, 
het aantal uren per student en eventuele obstakels 
dan hadden we een concretere velocity kunnen berekenen.
Toch is de huidige manier voldoende om te tonen dat onze planning realistisch was en dat we ons tempo consistent konden houden. 
dan hadden we een concretere velocity kunnen berekenen.  
Toch is onze huidige manier voldoende om te laten zien dat de planning realistisch was en dat ons tempo consistent bleef.
 ```
## Conclusie
Door het gebruik van **Agile** en duidelijke communicatie via de board konden we de voortgang goed opvolgen.  
De velocity was stabiel en groeide naarmate we beter op elkaar ingespeeld raakten.  
Het resultaat is dat alle user stories binnen de afgesproken termijn zijn afgerond, met een werkproces dat zowel **efficiënt** als **leerzaam** was.

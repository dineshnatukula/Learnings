The cleanup finished, and the application services stayed up. The only real movement was a few minutes of extra CPU while the big bet delete was running, plus the database copy falling behind and then catching up.
 
Times below are the log clock, which is UTC. That is 15:19–16:05 India time.
 
Restarts
 
No application pod restarted between 09:30 and 11:00 UTC. Bet placement, PRA, PTL, UI backend, favourites, bonus, wallet, player stats, and every erma-connector pod kept the same start.
 
CPU
 
No backend pod crossed 70% of the CPU it is allowed to use. The rise was a short spike at 10:07–10:11 UTC, the same minutes as the betplacement.bet delete (948,213 rows, about 4 minutes).
Pod	Before	                    Peak at 10:09	By 10:45
bettransferd	                0.00 cores	2.83 cores	0.00 cores
erma-connector-betplaced	    0.01 cores	0.97 cores	0.01 cores
player-risk-manager	            0.01 cores	1.03 cores	0.01 cores
 
Those three fell back as soon as that delete finished. The bet-placement connector’s memory went from 0.62 GB to 0.98 GB at 10:10 and was still 1.24 GB at 10:45.
 
The other cleanup pods barely moved. Favourites stayed at 0.01 cores. UI backend, wallet, bonus, PRA, PTL worker, player stats, and the other erma-connector pods (bettor, bog, PRA, PTL, fieldbook) stayed at about 0.01 cores and the same memory.
 
 
Database copy
 
The procedure paused whenever the database copy was more than 3,072 MB behind. It never stopped for good, and the logs have no error. Highest reading was 3,476 MB, on bet placement.
Database	Times it waited	Highest
betplacement	17	3,476 MB
pra	4	3,353 MB
wallettransaction	4	3,353 MB
bets	2	3,352 MB
playerstats	2	3,353 MB
bettransactions	2	3,152 MB
mtsri	2	3,153 MB
 
Bonus, UI backend, favourites, bet basket, campaign, and the top-ups did not wait.
 
Kafka
 
The consumer-lag chart stayed at the bottom. PRA, PTL, fieldbook, player stats, top bets, and the bet cache had 0 unread messages. Alert history and UI bet risks had 1–7 unread messages on market and notification topics. No Debezium lag number exists in Prometheus. The connector pods above are how that side shows up, and they did not stall.
 
Alerts
No alert fired for bet placement, PRA, PTL, Debezium, or Kafka consumer lag.
 
What the run deleted

2,114,871 rows, 44 brands, no error. The large ones were betplacement.bet 948,213, bettransaction 209,526, ptl 123,117, wallettransaction 107,018, bets.ermabet 101,667, and pra.pradata 97,240. Favourites deleted 0 event rows and 444 sport rows. After the check at 10:13, one top-up removed 92 late playerlog rows and one late plpref.player row.
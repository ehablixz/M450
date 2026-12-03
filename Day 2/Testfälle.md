## Abstrakte Testfälle

| Testfall | Eingabe: Kaufpreis P (CHF) | Erwarteter Rabatt | Erwarteter Endpreis |
|---|---|---|---|
| T1 | P < 0 | Fehlermeldung (ungültig) | – |
| T2 | 0 ≤ P < 15'000 | 0 % | P |
| T3 | 15'000 ≤ P ≤ 20'000 | 5 % | P × 0.95 |
| T4 | 20'000 < P < 25'000 | 7 % | P × 0.93 |
| T5 | P ≥ 25'000 | 8.5 % | P × 0.915 |

## Konkrete Testfälle

| Testfall | Kaufpreis (CHF) | Art | Erwarteter Rabatt | Rabatt (CHF) | Erwarteter Endpreis (CHF) |
|---|---|---|---|---|---|
| K1 | -1'000.00 | ungültig | Fehlermeldung | – | – |
| K2 | 10'000.00 | typischer Wert A | 0 % | 0.00 | 10'000.00 |
| K3 | 14'999.95 | Grenze A | 0 % | 0.00 | 14'999.95 |
| K4 | 15'000.00 | Grenze B | 5 % | 750.00 | 14'250.00 |
| K5 | 17'500.00 | typischer Wert B | 5 % | 875.00 | 16'625.00 |
| K6 | 20'000.00 | Grenze B | 5 % | 1'000.00 | 19'000.00 |
| K7 | 20'000.05 | Grenze C | 7 % | 1'400.00 | 18'600.05 |
| K8 | 22'000.00 | typischer Wert C | 7 % | 1'540.00 | 20'460.00 |
| K9 | 24'999.95 | Grenze C | 7 % | 1'750.00 | 23'249.95 |
| K10 | 25'000.00 | Grenze D | 8.5 % | 2'125.00 | 22'875.00 |
| K11 | 40'000.00 | typischer Wert D | 8.5 % | 3'400.00 | 36'600.00 |

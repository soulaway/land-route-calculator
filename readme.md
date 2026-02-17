# Land Route Calculator

Simple Spring Boot service, that is able to calculate any possible land route from one country to another. The objective is to take a list of country data in JSON format and calculate the route by utilizing individual countries border information. The data is taken from <a href="​https://raw.githubusercontent.com/mledoze/countries/master/countries.json">mledoze/countries</a> data-set.


# How to build & run

```
git clone git@github.com:soulaway/land-route-calculator.git && cd land-route-calculator/
mvn clean package spring-boot:run
```

# How to verify

doing a GET /routing/{source}/{destination} via HTTP/1.0​

```
curl http://127.0.0.1:8080/routing/KOR/PRT
```

results:

```
{"route":["KOR","PRK","RUS","POL","DEU","FRA","ESP","PRT"]}
```
# Webhook SQL Submission App (Spring Boot)
EMP_ID,
SUM(AMOUNT) AS total_salary,
DEPARTMENT,
MAX(SUM(AMOUNT)) OVER (PARTITION BY DEPARTMENT) AS max_salary
FROM PAYMENTS p
JOIN EMPLOYEE e2 ON p.EMP_ID = e2.EMP_ID
WHERE DAY(p.PAYMENT_TIME) != 1
GROUP BY EMP_ID, DEPARTMENT
) t
ON t.EMP_ID = e.EMP_ID
AND t.DEPARTMENT = d.DEPARTMENT_ID
AND t.total_salary = t.max_salary
ORDER BY d.DEPARTMENT_NAME;
```


---


## 🛠️ Build Instructions
To build the project jar locally:
```
mvn clean package
```
The JAR will appear in:
```
target/webhook-sql-app-1.0.0.jar
```
Run it using:
```
java -jar target/webhook-sql-app-1.0.0.jar
```


---


## 📂 Project Structure
```
root/
├── pom.xml
├── src/main/java/com/bajaj/Application.java
├── src/main/java/com/bajaj/runner/StartupRunner.java
├── src/main/java/com/bajaj/service/WebhookService.java
├── src/main/java/com/bajaj/dto/GenerateWebhookResponse.java
├── src/main/java/com/bajaj/dto/FinalQueryRequest.java
└── README.md
```


---


## ✔ Submission Checklist (as per exam requirements)
- Public GitHub repository containing:
- Source code
- Final JAR
- Downloadable JAR link
- GitHub repository link in this format:
```
https://github.com/your-username/your-repo.git
```


---


## 📧 Contact
For any queries or assistance, feel free to reach out!

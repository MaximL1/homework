# 🧪 Testing Guide for Jackpot Betting System

## 📋 Overview
This guide provides comprehensive testing instructions for the Jackpot Betting System, including manual testing, automated testing with Postman, and system verification.

## 🚀 Quick Start Testing

### 1. Import Postman Collection
1. Open Postman
2. Click **Import** button
3. Select the file: `postman/Jackpot_Betting_System.postman_collection.json`
4. The collection will be imported with all pre-configured requests

### 2. Set Environment Variables (Optional)
Create a new environment in Postman with:
- `baseUrl`: `http://localhost:8080`
- `jackpotId`: `456b7890-c123-4def-9012-345678901234`

## 🔄 Test Flow Scenarios

### Scenario 1: Complete Bet-to-Jackpot Flow
**Purpose**: Test the entire system from bet publishing to jackpot evaluation

**Steps**:
1. **Publish Standard Bet** 
   - Run: `Bet Management > Publish Bet - Standard`
   - Expected: `200 OK` with "Bet published successfully"
   - Note: BetId is automatically saved for next step

2. **Wait for Processing** (3-5 seconds)
   - Allow time for Kafka message processing

3. **Evaluate Jackpot**
   - Run: `Jackpot Management > Evaluate Jackpot - Last Published Bet`
   - Expected: `200 OK` with either:
     - "Congratulations! You won the jackpot: {amount}"
     - "No jackpot reward for this bet"

### Scenario 2: Validation Testing
**Purpose**: Verify input validation and error handling

**Steps**:
1. **Test Invalid Data**
   - Run: `Bet Management > Publish Bet - Invalid (Validation Test)`
   - Expected: `400 Bad Request` with validation errors

2. **Test Missing Bet Evaluation**
   - Run: `Jackpot Management > Evaluate Jackpot - Specific Bet ID`
   - Expected: `404 Not Found` if bet doesn't exist

### Scenario 3: Edge Case Testing
**Purpose**: Test minimum and maximum values

**Steps**:
1. **Minimum Bet Amount**
   - Run: `Bet Management > Publish Bet - Minimum Amount`
   - Expected: `200 OK` (0.01 should be accepted)

2. **Large Bet Amount**
   - Run: `Bet Management > Publish Bet - Large Amount`
   - Expected: `200 OK` (1000.00 should be accepted)

## 🛠️ Manual Testing with cURL

### Publish a Bet
```bash
curl -X POST http://localhost:8080/bets/publish \
  -H "Content-Type: application/json" \
  -d '{
    "betId": "123e4567-e89b-12d3-a456-426614174000",
    "userId": "987fcdeb-51a2-43d7-8f9e-123456789abc", 
    "jackpotId": "456b7890-c123-4def-9012-345678901234",
    "amount": 50.00
  }'
```

### Evaluate Jackpot
```bash
curl -X POST http://localhost:8080/jackpots/evaluate/123e4567-e89b-12d3-a456-426614174000 \
  -H "Content-Type: application/json"
```

### Test Validation
```bash
curl -X POST http://localhost:8080/bets/publish \
  -H "Content-Type: application/json" \
  -d '{
    "betId": null,
    "userId": "987fcdeb-51a2-43d7-8f9e-123456789abc",
    "jackpotId": "456b7890-c123-4def-9012-345678901234", 
    "amount": -10.00
  }'
```

## 🔍 System Verification

### Check Application Health
```bash
curl http://localhost:8080/actuator/health
```
**Expected Response**:
```json
{"status":"UP"}
```

### Verify Kafka Topics
```bash
docker exec -it kafka kafka-topics --bootstrap-server localhost:9092 --list
```
**Expected**: Should show `jackpot-bets` topic

### Check H2 Database
1. Open: http://localhost:8080/h2-console
2. JDBC URL: `jdbc:h2:mem:testdb`
3. Username: `sa`
4. Password: `password`

**Verify Tables**:
```sql
-- Check if tables exist
SELECT TABLE_NAME FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA='PUBLIC';

-- Check published bets
SELECT * FROM BETS ORDER BY CREATED_AT DESC;

-- Check jackpot contributions  
SELECT * FROM JACKPOT_CONTRIBUTIONS ORDER BY CREATED_AT DESC;

-- Check jackpot rewards
SELECT * FROM JACKPOT_REWARDS ORDER BY CREATED_AT DESC;
```

## 📊 Performance Testing

### Load Testing with Postman
1. Select the collection
2. Click **Run Collection**
3. Set iterations: 10-50
4. Set delay: 1000ms between requests
5. Monitor response times and success rates

### Expected Performance Metrics
- **Response Time**: < 500ms for bet publishing
- **Success Rate**: 100% for valid requests
- **Throughput**: 10+ requests/second

## ❌ Error Scenarios to Test

### 1. Invalid UUID Format
```json
{
  "betId": "invalid-uuid",
  "userId": "987fcdeb-51a2-43d7-8f9e-123456789abc",
  "jackpotId": "456b7890-c123-4def-9012-345678901234",
  "amount": 50.00
}
```
**Expected**: `400 Bad Request`

### 2. Negative Amount
```json
{
  "betId": "123e4567-e89b-12d3-a456-426614174000",
  "userId": "987fcdeb-51a2-43d7-8f9e-123456789abc",
  "jackpotId": "456b7890-c123-4def-9012-345678901234",
  "amount": -1.00
}
```
**Expected**: `400 Bad Request` with validation message

### 3. Missing Required Fields
```json
{
  "userId": "987fcdeb-51a2-43d7-8f9e-123456789abc",
  "amount": 50.00
}
```
**Expected**: `400 Bad Request` with field validation errors

## 🐛 Troubleshooting Test Issues

### Issue: Connection Refused (ECONNREFUSED)
**Solution**:
```bash
# Check if application is running
docker-compose ps

# Check application logs
docker-compose logs homework-app

# Restart if needed
docker-compose restart homework-app
```

### Issue: Bet Not Found During Evaluation
**Cause**: Kafka processing delay or bet not saved
**Solution**:
1. Wait 5-10 seconds after publishing
2. Check H2 database for bet existence
3. Check Kafka consumer logs:
```bash
docker-compose logs homework-app | grep "Received bet message"
```

### Issue: Validation Errors Not Appearing
**Cause**: Incorrect request format
**Solution**: 
- Ensure `Content-Type: application/json` header
- Verify JSON syntax is valid
- Check field names match exactly

## 📈 Test Results Interpretation

### Successful Bet Publishing
```
Status: 200 OK
Body: "Bet published successfully"
```

### Successful Jackpot Win
```
Status: 200 OK  
Body: "Congratulations! You won the jackpot: 1500.00"
```

### No Jackpot Win
```
Status: 200 OK
Body: "No jackpot reward for this bet"
```

### Validation Error
```
Status: 400 Bad Request
Body: "betId: must not be null; amount: must be greater than zero"
```

### Bet Not Found
```
Status: 404 Not Found  
Body: "Bet not found: 123e4567-e89b-12d3-a456-426614174000"
```

## 📝 Test Checklist

### Pre-Testing
- [ ] Docker containers are running
- [ ] Application responds to health check
- [ ] Kafka topics exist
- [ ] H2 database is accessible

### Functional Testing  
- [ ] Bet publishing works with valid data
- [ ] Validation rejects invalid data
- [ ] Jackpot evaluation works for existing bets
- [ ] Error handling returns appropriate status codes
- [ ] Edge cases (min/max amounts) work correctly

### Integration Testing
- [ ] Kafka message flow works end-to-end
- [ ] Database operations complete successfully  
- [ ] Contribution calculations are correct
- [ ] Reward evaluation logic functions properly

### Performance Testing
- [ ] Response times are acceptable
- [ ] System handles concurrent requests
- [ ] No memory leaks during load testing
- [ ] Error rates remain low under load

---

**Happy Testing! 🎯**

For additional help, check the main README.md or open an issue in the repository.

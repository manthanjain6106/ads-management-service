# Ad Optimization System

This microservice implements an **agnostic algorithm** for automatic ad set optimization based on performance metrics.

## 🧠 Algorithm Overview

The optimization algorithm follows this procedure:

```pseudocode
procedure OptimizeAdSet(adSet):
    launch(adSet)
    
    loop:
        if adSet.spend >= 2 * targetCostPerResult AND adSet.results < 1 then
            kill(adSet)
            identify_bottleneck_and_iterate()
            return

        maintain_budget(adSet)

        if adSet.costPerResult > 3 * targetCostPerResult then
            kill(adSet)
            identify_bottleneck_and_iterate()
            return

        if NOT qualified(adSet) then
            if adSet.spend >= 150 AND adSet.spend <= 500 then
                // may be too little spend, check leads
                maintain_budget(adSet)
            else if adSet.spend > 500 then
                kill(adSet)
                identify_bottleneck_and_iterate()
                return
        else
            // we have qualified leads, conversations, or calls
            scale_budget(adSet, by=20%)

        // continue iteration until manually stopped or adSet is killed
end procedure
```

## 🚀 Key Features

### 1. **Automatic Optimization**
- **Scheduled Tasks**: Runs optimization every hour and comprehensive checks every 6 hours
- **Real-time Processing**: Individual ad sets can be optimized on-demand
- **Async Processing**: Non-blocking optimization runs in background

### 2. **Smart Decision Making**
- **Kill Conditions**: Automatically kills underperforming ad sets
- **Budget Scaling**: Increases budget by 20% for qualified ad sets
- **Budget Maintenance**: Maintains budget for ad sets in testing phase

### 3. **Performance Tracking**
- **Metrics Monitoring**: Tracks spend, results, cost per result
- **Optimization History**: Complete audit trail of all optimization actions
- **Statistics Dashboard**: Real-time optimization statistics

### 4. **Flexible Management**
- **Manual Control**: Start/stop optimization for individual ad sets
- **Bulk Operations**: Optimize all active ad sets at once
- **Status Management**: Pause/resume ad sets as needed

## 📊 API Endpoints

### Ad Set Management
```
GET    /api/v1/adsets                           # Get all ad sets
GET    /api/v1/adsets/{id}                      # Get ad set by ID
POST   /api/v1/adsets                           # Create new ad set
PUT    /api/v1/adsets/{id}                      # Update ad set
DELETE /api/v1/adsets/{id}                      # Delete ad set

GET    /api/v1/adsets/status/{status}           # Get ad sets by status
GET    /api/v1/adsets/campaign/{campaignId}     # Get ad sets by campaign
GET    /api/v1/adsets/advertiser/{advertiserId} # Get ad sets by advertiser
GET    /api/v1/adsets/active-for-optimization   # Get active ad sets
```

### Optimization Control
```
POST   /api/v1/adsets/{id}/optimize             # Start optimization for specific ad set
POST   /api/v1/adsets/optimize-all              # Start optimization for all active ad sets
PUT    /api/v1/adsets/{id}/metrics              # Update ad set metrics
POST   /api/v1/adsets/{id}/pause                # Pause ad set
POST   /api/v1/adsets/{id}/resume               # Resume ad set
GET    /api/v1/adsets/optimization-stats        # Get optimization statistics
```

### Optimization History
```
GET    /api/v1/optimization-history/adset/{adSetId}  # Get history for ad set
GET    /api/v1/optimization-history/action/{action}  # Get history by action
GET    /api/v1/optimization-history/recent           # Get recent history
GET    /api/v1/optimization-history/stats            # Get optimization stats
```

## 🔧 Configuration

### Ad Set Properties
- **targetCostPerResult**: Target cost per conversion/result
- **budget**: Current budget allocation
- **spend**: Amount spent so far
- **results**: Number of conversions/results achieved
- **costPerResult**: Calculated cost per result (spend/results)

### Optimization Rules
- **Kill Condition 1**: `spend >= 2 * targetCostPerResult AND results < 1`
- **Kill Condition 2**: `costPerResult > 3 * targetCostPerResult`
- **Kill Condition 3**: `spend > 500 AND NOT qualified`
- **Scale Condition**: `qualified AND has results`
- **Maintain Condition**: `spend between 150-500 AND NOT qualified`

## 📈 Optimization Actions

### 1. **LAUNCH**
- Starts the ad set optimization process
- Sets status to ACTIVE and optimization status to RUNNING

### 2. **KILL**
- Terminates underperforming ad sets
- Records reason for killing (bottleneck analysis)
- Triggers iteration process for new ad set creation

### 3. **SCALE**
- Increases budget by 20% for qualified ad sets
- Records scale factor and new budget amount
- Sets optimization status to SCALED

### 4. **MAINTAIN**
- Keeps current budget for testing phase ad sets
- Sets optimization status to MAINTAINED
- Continues monitoring for qualification

## 🎯 Usage Examples

### Create an Ad Set
```json
POST /api/v1/adsets
{
  "name": "Summer Campaign",
  "campaignId": "campaign-123",
  "targetCostPerResult": 50.00,
  "budget": 1000.00,
  "spend": 0.00,
  "results": 0,
  "costPerResult": 0.00,
  "advertiserId": "advertiser-456"
}
```

### Start Optimization
```bash
POST /api/v1/adsets/{adSetId}/optimize
```

### Update Metrics
```bash
PUT /api/v1/adsets/{adSetId}/metrics?spend=150.00&results=3
```

### Get Optimization Statistics
```bash
GET /api/v1/adsets/optimization-stats
```

## 🔄 Scheduled Tasks

### Hourly Optimization Check
- Runs every hour
- Checks active ad sets that need optimization
- Starts optimization for ad sets that haven't been optimized recently

### Comprehensive Optimization
- Runs every 6 hours
- Optimizes all active ad sets
- Ensures no ad sets are missed

### Cleanup Task
- Runs daily at 2 AM
- Removes old killed ad sets (older than 30 days)
- Maintains database performance

## 📊 Monitoring & Analytics

### Real-time Metrics
- Total ad sets
- Active ad sets
- Killed ad sets
- Scaled ad sets

### Optimization History
- Complete audit trail
- Action tracking (LAUNCH, KILL, SCALE, MAINTAIN)
- Performance metrics before/after
- Bottleneck analysis

### Performance Insights
- Cost per result trends
- Budget scaling patterns
- Kill reasons analysis
- Optimization success rates

## 🚀 Getting Started

1. **Start the Service**
   ```bash
   docker-compose up -d
   ```

2. **Create Sample Data**
   The service automatically creates sample ads and ad sets for testing.

3. **Start Optimization**
   ```bash
   curl -X POST http://localhost:8080/api/v1/adsets/optimize-all
   ```

4. **Monitor Progress**
   ```bash
   curl http://localhost:8080/api/v1/adsets/optimization-stats
   ```

## 🔍 Troubleshooting

### Common Issues
- **Ad sets not optimizing**: Check if they're ACTIVE and have RUNNING optimization status
- **High kill rate**: Review target cost per result settings
- **No scaling**: Ensure ad sets have qualified results

### Debug Endpoints
- `/api/v1/actuator/health` - Service health
- `/api/v1/actuator/metrics` - Performance metrics
- `/api/v1/optimization-history/recent` - Recent optimization actions

## 📝 Logs

The service provides comprehensive logging:
- Optimization decisions and reasoning
- Performance metrics updates
- Error handling and recovery
- Bottleneck analysis details

Logs are available in:
- Console output
- File: `logs/ads-management-service.log`
- Docker logs: `docker-compose logs -f ads-service`

# PlantSpace Settings - Firebase Deployment Script
# This script deploys Firestore rules and indexes

Write-Host "🌱 PlantSpace Settings Deployment Script" -ForegroundColor Green
Write-Host "=========================================" -ForegroundColor Green
Write-Host ""

# Check if Firebase CLI is installed
Write-Host "📋 Checking prerequisites..." -ForegroundColor Cyan
try {
    $firebaseVersion = firebase --version
    Write-Host "✓ Firebase CLI detected: $firebaseVersion" -ForegroundColor Green
} catch {
    Write-Host "✗ Firebase CLI not found!" -ForegroundColor Red
    Write-Host "Please install Firebase CLI: npm install -g firebase-tools" -ForegroundColor Yellow
    exit 1
}

Write-Host ""
Write-Host "📁 Current directory: $PWD" -ForegroundColor Cyan
Write-Host ""

# Confirm deployment
Write-Host "⚠️  You are about to deploy:" -ForegroundColor Yellow
Write-Host "   • Firestore Rules (firestore.rules)" -ForegroundColor White
Write-Host "   • Firestore Indexes (firestore.indexes.json)" -ForegroundColor White
Write-Host ""
$confirmation = Read-Host "Continue with deployment? (y/n)"

if ($confirmation -ne 'y' -and $confirmation -ne 'Y') {
    Write-Host "❌ Deployment cancelled." -ForegroundColor Red
    exit 0
}

Write-Host ""
Write-Host "🔐 Logging in to Firebase..." -ForegroundColor Cyan
firebase login

Write-Host ""
Write-Host "🚀 Step 1: Deploying Firestore Rules..." -ForegroundColor Cyan
Write-Host "---------------------------------------" -ForegroundColor DarkGray

try {
    firebase deploy --only firestore:rules
    Write-Host "✓ Firestore Rules deployed successfully!" -ForegroundColor Green
} catch {
    Write-Host "✗ Failed to deploy Firestore Rules" -ForegroundColor Red
    Write-Host "Error: $_" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "📊 Step 2: Deploying Firestore Indexes..." -ForegroundColor Cyan
Write-Host "-----------------------------------------" -ForegroundColor DarkGray

try {
    firebase deploy --only firestore:indexes
    Write-Host "✓ Firestore Indexes deployed successfully!" -ForegroundColor Green
} catch {
    Write-Host "✗ Failed to deploy Firestore Indexes" -ForegroundColor Red
    Write-Host "Error: $_" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "🎉 Deployment Complete!" -ForegroundColor Green
Write-Host "======================" -ForegroundColor Green
Write-Host ""
Write-Host "✅ Next Steps:" -ForegroundColor Cyan
Write-Host "   1. Verify deployment in Firebase Console" -ForegroundColor White
Write-Host "   2. Test settings in your app" -ForegroundColor White
Write-Host "   3. Monitor Firestore usage" -ForegroundColor White
Write-Host ""
Write-Host "📚 Documentation:" -ForegroundColor Cyan
Write-Host "   • DEPLOY_SETTINGS.md - Full deployment guide" -ForegroundColor White
Write-Host "   • SETTINGS_QUICK_START.md - Quick start guide" -ForegroundColor White
Write-Host "   • COMPLETE_SETTINGS_IMPLEMENTATION.md - Implementation details" -ForegroundColor White
Write-Host ""
Write-Host "🌱 PlantSpace Settings v1.1.0 Ready!" -ForegroundColor Green
Write-Host ""

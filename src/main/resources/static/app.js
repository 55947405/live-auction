// WebSocket connection
let stompClient = null;
let auctions = [];
let selectedAuction = null;

const auctionGrid = document.getElementById('auctionGrid');
const connectionStatus = document.getElementById('connectionStatus');
const bidModal = document.getElementById('bidModal');
const modalBody = document.getElementById('modalBody');
const toastContainer = document.getElementById('toastContainer');
const usernameInput = document.getElementById('usernameInput');

// Load saved username
usernameInput.value = localStorage.getItem('auctionUsername') || '';
usernameInput.addEventListener('change', () => {
  localStorage.setItem('auctionUsername', usernameInput.value.trim());
});

// Connect to WebSocket
function connect() {
  const socket = new SockJS('/ws');
  stompClient = Stomp.over(socket);
  stompClient.debug = null;

  stompClient.connect({}, onConnected, onError);
}

function onConnected() {
  connectionStatus.innerHTML = '<span class="dot"></span> Live';
  connectionStatus.classList.add('connected');

  stompClient.subscribe('/topic/auctions', (message) => {
    auctions = JSON.parse(message.body);
    renderAuctions();
  });

  stompClient.subscribe('/topic/bidResult', (message) => {
    const result = JSON.parse(message.body);
    handleBidResult(result);
  });

  fetchAuctions();
}

function onError() {
  connectionStatus.innerHTML = '<span class="dot"></span> Disconnected';
  connectionStatus.classList.remove('connected');
  showToast('Connection lost. Reconnecting...', 'error');
  setTimeout(connect, 3000);
}

// Fetch auctions via REST
async function fetchAuctions() {
  try {
    const response = await fetch('/api/auctions');
    auctions = await response.json();
    renderAuctions();
  } catch (err) {
    auctionGrid.innerHTML = '<p class="loading">Failed to load auctions</p>';
  }
}

// Render auction cards
function renderAuctions() {
  if (auctions.length === 0) {
    auctionGrid.innerHTML = '<p class="loading">No active auctions right now</p>';
    return;
  }

  // Update stats banner
  const totalBids = auctions.reduce((sum, a) => sum + a.totalBids, 0);
  const highestBid = Math.max(...auctions.map(a => parseFloat(a.currentBid)));
  document.getElementById('statAuctions').textContent = auctions.length;
  document.getElementById('statBids').textContent = totalBids;
  document.getElementById('statHighest').textContent = '₹' + formatNumber(highestBid);

  auctionGrid.innerHTML = auctions.map(auction => `
    <div class="auction-card" id="card-${auction.id}" onclick="openBidModal(${auction.id})">
      <div class="card-image">
        <img src="${auction.imageUrl}" alt="${escapeHtml(auction.title)}" 
             onerror="this.src='https://via.placeholder.com/400x180/1a1a2e/f0f0f0?text=Auction+Item'" />
        <span class="live-badge">● LIVE</span>
      </div>
      <div class="card-body">
        <div class="title">${escapeHtml(auction.title)}</div>
        <div class="description">${escapeHtml(auction.description)}</div>
        <div class="bid-info">
          <div>
            <div class="bid-label">Current Bid</div>
            <div class="current-bid">₹${formatNumber(auction.currentBid)}</div>
          </div>
          <div class="stats">
            <div class="bids-count">🔥 ${auction.totalBids} bid${auction.totalBids !== 1 ? 's' : ''}</div>
            <div class="time-left">${getTimeLeft(auction.endTime)}</div>
          </div>
        </div>
      </div>
    </div>
  `).join('');

  // Update modal if open
  if (selectedAuction) {
    const updated = auctions.find(a => a.id === selectedAuction.id);
    if (updated) {
      selectedAuction = updated;
      renderModal();
    }
  }
}

// Open bid modal
function openBidModal(auctionId) {
  selectedAuction = auctions.find(a => a.id === auctionId);
  if (!selectedAuction) return;

  stompClient.subscribe('/topic/auction/' + auctionId, (message) => {
    const result = JSON.parse(message.body);
    const card = document.getElementById('card-' + auctionId);
    if (card) {
      card.classList.add('bid-pulse');
      setTimeout(() => card.classList.remove('bid-pulse'), 600);
    }
  });

  renderModal();
  bidModal.classList.remove('hidden');
}

function renderModal() {
  const minBid = (parseFloat(selectedAuction.currentBid) + 1).toFixed(2);
  modalBody.innerHTML = `
    <h2>${escapeHtml(selectedAuction.title)}</h2>
    <div class="modal-bid-current">₹${formatNumber(selectedAuction.currentBid)}</div>
    <div class="modal-bidder">
      ${selectedAuction.currentBidder 
        ? `👑 Leading: <strong>${escapeHtml(selectedAuction.currentBidder)}</strong> · ${selectedAuction.totalBids} bids`
        : '🎯 No bids yet — be the first!'}
    </div>
    <div class="bid-form">
      <input type="number" id="bidAmount" placeholder="₹${minBid}" min="${minBid}" step="1" />
      <button onclick="placeBid()">BID NOW</button>
    </div>
  `;
}

function closeModal() {
  bidModal.classList.add('hidden');
  selectedAuction = null;
}

// Place a bid via WebSocket
function placeBid() {
  const username = usernameInput.value.trim();
  if (!username) {
    showToast('Enter your name first!', 'error');
    usernameInput.focus();
    return;
  }

  const amountInput = document.getElementById('bidAmount');
  const amount = parseFloat(amountInput.value);

  if (!amount || amount <= parseFloat(selectedAuction.currentBid)) {
    showToast('Bid must be higher than ₹' + formatNumber(selectedAuction.currentBid), 'error');
    return;
  }

  stompClient.send('/app/bid', {}, JSON.stringify({
    auctionId: selectedAuction.id,
    bidderName: username,
    amount: amount
  }));

  amountInput.value = '';
}

// Handle bid result notification
function handleBidResult(result) {
  if (result.accepted) {
    showToast(`🎉 ${result.bidderName} bid ₹${formatNumber(result.amount)}!`, 'success');
  }
}

// Utilities
function getTimeLeft(endTime) {
  const end = new Date(endTime);
  const now = new Date();
  const diff = end - now;

  if (diff <= 0) return 'Ended';

  const hours = Math.floor(diff / 3600000);
  const mins = Math.floor((diff % 3600000) / 60000);

  if (hours > 0) return `${hours}h ${mins}m left`;
  return `${mins}m left`;
}

function formatNumber(num) {
  return parseFloat(num).toLocaleString('en-IN', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}

function escapeHtml(text) {
  const div = document.createElement('div');
  div.textContent = text || '';
  return div.innerHTML;
}

function showToast(message, type = 'info') {
  const toast = document.createElement('div');
  toast.className = `toast ${type}`;
  toast.textContent = message;
  toastContainer.appendChild(toast);
  setTimeout(() => {
    toast.style.opacity = '0';
    toast.style.transform = 'translateX(100%)';
    toast.style.transition = 'all 0.3s ease';
    setTimeout(() => toast.remove(), 300);
  }, 3500);
}

// Close modal on outside click
bidModal.addEventListener('click', (e) => {
  if (e.target === bidModal) closeModal();
});

// Keyboard shortcut
document.addEventListener('keydown', (e) => {
  if (e.key === 'Escape') closeModal();
});

// Update timers every 30 seconds
setInterval(() => renderAuctions(), 30000);

// Connect on load
connect();

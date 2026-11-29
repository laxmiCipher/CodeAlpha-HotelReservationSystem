const API = "";
let currentRoomPrice = 0;

// Real images for the rooms (Updated Penthouse image)
const roomImages = {
  "Standard": "https://images.unsplash.com/photo-1611892440504-42a792e24d32?q=80&w=1000&auto=format&fit=crop",
  "Deluxe": "https://images.unsplash.com/photo-1582719478250-c89cae4dc85b?q=80&w=1000&auto=format&fit=crop",
  "Suite": "https://images.unsplash.com/photo-1631049307264-da0ec9d70304?q=80&w=1000&auto=format&fit=crop",
  "Penthouse": "https://images.unsplash.com/photo-1590490360182-c33d57733427?q=80&w=1000&auto=format&fit=crop"
};

// --- DARK MODE TOGGLE LOGIC ---
const themeToggleBtn = document.getElementById('theme-toggle');
const body = document.body;

// Check local storage for saved theme
if (localStorage.getItem('theme') === 'dark') {
  body.classList.add('dark-mode');
  themeToggleBtn.innerHTML = '<i class="fa-solid fa-sun"></i>';
}

themeToggleBtn.addEventListener('click', () => {
  body.classList.toggle('dark-mode');
  
  if (body.classList.contains('dark-mode')) {
    localStorage.setItem('theme', 'dark');
    themeToggleBtn.innerHTML = '<i class="fa-solid fa-sun"></i>';
  } else {
    localStorage.setItem('theme', 'light');
    themeToggleBtn.innerHTML = '<i class="fa-solid fa-moon"></i>';
  }
});
// ------------------------------

async function loadRooms() {
  const res = await fetch(`${API}/api/rooms`);
  const rooms = await res.json();
  
  const grid = document.getElementById('rooms-container');
  grid.innerHTML = "";

  rooms.forEach(r => {
    let baseType = "Standard";
    if (r.type.includes("Deluxe")) baseType = "Deluxe";
    if (r.type.includes("Suite")) baseType = "Suite";
    if (r.type.includes("Penthouse")) baseType = "Penthouse";

    const imgUrl = roomImages[baseType];
    const isNight = r.type.includes("Night");
    
    let badges = `<div class="room-badge">${baseType}</div>`;
    if (isNight) {
      badges = `<div class="room-badge night"><i class="fa-solid fa-moon"></i> Night View</div>`;
    } else if (baseType === "Suite" || baseType === "Penthouse") {
      badges = `<div class="room-badge suite"><i class="fa-solid fa-crown"></i> ${baseType}</div>`;
    }

    const div = document.createElement('div');
    div.className = 'room-card';
    div.innerHTML = `
      <div class="room-img" style="background-image: url('${imgUrl}');">
        ${badges}
      </div>
      <div class="room-info">
        <h3>Room ${r.room}</h3>
        
        <!-- Displays the specific location string from Java -->
        <p style="color: var(--primary); font-size: 0.85rem; font-weight: 700; margin-bottom: 8px; display: flex; align-items: center; gap: 5px;">
          <i class="fa-solid fa-location-dot"></i> ${r.location}
        </p>
        
        <p class="room-status ${r.booked ? 'status-booked' : 'status-available'}">
          <i class="fa-solid ${r.booked ? 'fa-circle-xmark' : 'fa-circle-check'}"></i> 
          ${r.booked ? 'Currently Booked' : 'Available'}
        </p>
        <p style="color: var(--text-muted); font-size: 0.9rem; margin-bottom: 15px;">
          ${r.type}
        </p>
        <div class="room-footer">
          <div class="room-price">$${r.price.toFixed(2)} <span>/ night</span></div>
          <button class="book-btn" ${r.booked ? 'disabled' : ''} onclick="openModal(${r.room}, '${r.type}', ${r.price})">
            ${r.booked ? 'Sold Out' : 'Book Now'}
          </button>
        </div>
      </div>
    `;
    grid.appendChild(div);
  });
}

async function loadReservations() {
  const res = await fetch(`${API}/api/reservations`);
  const data = await res.json();
  
  const tbody = document.getElementById('reservations-table');
  tbody.innerHTML = "";

  if (data.length === 0) {
    tbody.innerHTML = `<tr><td colspan="6" style="text-align:center; color: var(--text-muted); padding: 40px;">No active reservations found.</td></tr>`;
    return;
  }

  data.forEach(r => {
    const tr = document.createElement('tr');
    tr.innerHTML = `
      <td><strong>${r.guest}</strong></td>
      <td>${r.phone}</td>
      <td>Room ${r.room}</td>
      <td>${r.nights} Night(s)</td>
      <td style="color: var(--primary); font-weight: 800;">$${r.cost.toFixed(2)}</td>
      <td><button class="cancel-btn" onclick="cancelReservation(${r.room})"><i class="fa-solid fa-trash"></i> Cancel</button></td>
    `;
    tbody.appendChild(tr);
  });
}

function openModal(room, type, price) {
  document.getElementById('modal-room-number').textContent = `#${room}`;
  document.getElementById('modal-room-type').textContent = type;
  document.getElementById('book-room-number').value = room;
  currentRoomPrice = price;
  updateCost();
  
  document.getElementById('booking-modal').classList.remove('hidden');
}

function closeModal() {
  document.getElementById('booking-modal').classList.add('hidden');
  document.getElementById('booking-form').reset();
  document.getElementById('booking-msg').textContent = "";
}

function updateCost() {
  const nights = document.getElementById('stay-nights').value || 1;
  document.getElementById('total-cost').textContent = `$${(nights * currentRoomPrice).toFixed(2)}`;
}

async function cancelReservation(room) {
  if (!confirm("Are you sure you want to cancel this reservation?")) return;
  
  await fetch(`${API}/api/cancel`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ room })
  });
  
  loadRooms();
  loadReservations();
}

document.getElementById('booking-form').addEventListener('submit', async (e) => {
  e.preventDefault();
  
  const name = document.getElementById('guest-name').value;
  const phone = document.getElementById('guest-phone').value;
  const room = document.getElementById('book-room-number').value;
  const nights = document.getElementById('stay-nights').value;
  const msg = document.getElementById('booking-msg');

  const res = await fetch(`${API}/api/book`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ name, phone, room, nights })
  });

  if (res.ok) {
    msg.style.color = "#10B981";
    msg.textContent = "✔ Booking Confirmed Successfully!";
    setTimeout(() => {
      closeModal();
      loadRooms();
      loadReservations();
    }, 1000);
  } else {
    const err = await res.json();
    msg.style.color = "#EF4444";
    msg.textContent = "✕ " + (err.error || "Booking failed.");
  }
});

// Start
loadRooms();
loadReservations();
let photos = Array.isArray(window.INITIAL_PHOTOS)
  ? window.INITIAL_PHOTOS.map((p) => ({
      id: p.id,
      desc: p.title || "",
      tags: Array.isArray(p.tags) ? p.tags : [],
      url: p.imagePath || "",
      createdAt: Number(p.id) || 0
    }))
  : [];

let currentPage = 1;
const itemsPerPage = 6;
let deleteTargetId = null;
let editTargetId = null;

function getCsrfHeaders() {
  const tokenMeta = document.querySelector('meta[name="_csrf"]');
  const headerMeta = document.querySelector('meta[name="_csrf_header"]');
  const headers = {};
  if (tokenMeta && headerMeta && tokenMeta.content && headerMeta.content) {
    headers[headerMeta.content] = tokenMeta.content;
  }
  return headers;
}

function syncSearch(val) {
  const globalInput = document.getElementById("globalSearch");
  if (globalInput && globalInput.value !== val) {
    globalInput.value = val;
  }
  applyFilter();
}

function applyFilter() {
  currentPage = 1;
  renderGallery();
}

function closeAllActionMenus() {
  document.querySelectorAll(".action-menu.open").forEach((menu) => {
    menu.classList.remove("open");
  });
}

function renderGallery() {
  const globalSearchEl = document.getElementById("globalSearch");
  const keyword = (globalSearchEl ? globalSearchEl.value : "").trim().toLowerCase();
  const sortOrder = document.getElementById("sortOrder").value;

  let filtered = photos.filter((item) => {
    if (!keyword) return true;
    const terms = keyword.split(/\s+/);
    const searchableText = `${item.desc.toLowerCase()} ${item.tags.join(" ").toLowerCase()}`;
    return terms.every((term) => searchableText.includes(term));
  });

  filtered.sort((a, b) => {
    return sortOrder === "newest" ? b.createdAt - a.createdAt : a.createdAt - b.createdAt;
  });

  const totalItems = filtered.length;
  const totalPages = Math.max(1, Math.ceil(totalItems / itemsPerPage));
  if (currentPage > totalPages) currentPage = totalPages;

  const startIndex = (currentPage - 1) * itemsPerPage;
  const endIndex = Math.min(startIndex + itemsPerPage, totalItems);
  const paginatedItems = filtered.slice(startIndex, endIndex);

  document.getElementById("heroPhotoCount").textContent = `${photos.length} foto`;
  document.getElementById("toolbarPhotoCount").textContent = `${totalItems} gambar milikmu`;

  const grid = document.getElementById("photoGrid");
  grid.innerHTML = "";

  if (paginatedItems.length === 0) {
    const emptyMsg = document.createElement("p");
    emptyMsg.className = "empty-message";
    emptyMsg.textContent = "Tidak ada gambar yang sesuai dengan pencarian.";
    grid.appendChild(emptyMsg);
  } else {
    paginatedItems.forEach((photo) => {
      const card = document.createElement("article");
      card.className = "photo-card";

      const frame = document.createElement("div");
      frame.className = "photo-frame";

      const img = document.createElement("img");
      img.src = photo.url;
      img.alt = photo.desc;

      const actions = document.createElement("div");
      actions.className = "card-actions";

      const menuWrapper = document.createElement("div");
      menuWrapper.className = "menu-wrapper";

      const moreBtn = document.createElement("button");
      moreBtn.type = "button";
      moreBtn.className = "btn-more";
      moreBtn.setAttribute("aria-label", "Opsi gambar");
      moreBtn.innerHTML = "⋮";

      const dropdown = document.createElement("div");
      dropdown.className = "action-menu";

      const editBtn = document.createElement("button");
      editBtn.type = "button";
      editBtn.className = "menu-item";
      editBtn.textContent = "Ubah gambar";
      editBtn.addEventListener("click", (e) => {
        e.stopPropagation();
        closeAllActionMenus();
        openFormModal("edit", photo.id);
      });

      const deleteBtn = document.createElement("button");
      deleteBtn.type = "button";
      deleteBtn.className = "menu-item danger";
      deleteBtn.textContent = "Hapus";
      deleteBtn.addEventListener("click", (e) => {
        e.stopPropagation();
        closeAllActionMenus();
        openDeleteModal(photo.id);
      });

      dropdown.appendChild(editBtn);
      dropdown.appendChild(deleteBtn);

      moreBtn.addEventListener("click", (e) => {
        e.stopPropagation();
        const isAlreadyOpen = dropdown.classList.contains("open");
        closeAllActionMenus();
        if (!isAlreadyOpen) {
          dropdown.classList.add("open");
        }
      });

      menuWrapper.appendChild(moreBtn);
      menuWrapper.appendChild(dropdown);
      actions.appendChild(menuWrapper);

      const overlay = document.createElement("div");
      overlay.className = "photo-overlay";

      const descEl = document.createElement("div");
      descEl.className = "photo-desc";
      descEl.textContent = photo.desc;

      const tagsEl = document.createElement("div");
      tagsEl.className = "photo-tags";
      tagsEl.textContent = photo.tags.join(" · ");

      overlay.appendChild(descEl);
      overlay.appendChild(tagsEl);

      frame.appendChild(img);
      frame.appendChild(actions);
      frame.appendChild(overlay);

      card.appendChild(frame);
      grid.appendChild(card);
    });
  }

  const infoEl = document.getElementById("paginationInfo");
  if (infoEl) {
    infoEl.textContent =
      totalItems === 0
        ? "Menampilkan 0 gambar"
        : `Menampilkan ${startIndex + 1}–${endIndex} dari ${totalItems} gambar`;
  }

  const controlsEl = document.getElementById("paginationControls");
  if (controlsEl) {
    controlsEl.innerHTML = "";

    const prevBtn = document.createElement("button");
    prevBtn.type = "button";
    prevBtn.className = "page-btn";
    prevBtn.textContent = "Sebelumnya";
    prevBtn.disabled = currentPage === 1;
    prevBtn.addEventListener("click", () => changePage(currentPage - 1));
    controlsEl.appendChild(prevBtn);

    for (let i = 1; i <= totalPages; i++) {
      const pageBtn = document.createElement("button");
      pageBtn.type = "button";
      pageBtn.className = i === currentPage ? "page-number active" : "page-number";
      pageBtn.textContent = String(i);
      pageBtn.addEventListener("click", () => changePage(i));
      controlsEl.appendChild(pageBtn);
    }

    const nextBtn = document.createElement("button");
    nextBtn.type = "button";
    nextBtn.className = "page-btn";
    nextBtn.textContent = "Berikutnya";
    nextBtn.disabled = currentPage === totalPages;
    nextBtn.addEventListener("click", () => changePage(currentPage + 1));
    controlsEl.appendChild(nextBtn);
  }
}

function changePage(page) {
  currentPage = page;
  renderGallery();
}

function switchTab(tab) {
  document.getElementById("tabPhotos").classList.toggle("active", tab === "photos");
  document.getElementById("tabAbout").classList.toggle("active", tab === "about");
  document.getElementById("sectionPhotos").style.display = tab === "photos" ? "block" : "none";
  document.getElementById("sectionAbout").classList.toggle("active", tab === "about");
}

function openDeleteModal(id) {
  const photo = photos.find((p) => p.id === id);
  if (!photo) return;
  deleteTargetId = id;
  document.getElementById("deleteModalText").textContent =
    `"${photo.desc}" akan dihapus permanen dari galeri.`;
  document.getElementById("deleteModal").classList.add("show");
}

function closeDeleteModal() {
  deleteTargetId = null;
  document.getElementById("deleteModal").classList.remove("show");
}

async function confirmDelete() {
  if (deleteTargetId === null) return;

  const targetId = deleteTargetId;
  try {
    const res = await fetch(`/api/profil/foto/${targetId}`, {
      method: "DELETE",
      headers: {
        ...getCsrfHeaders()
      }
    });

    if (!res.ok) {
      const err = await res.json().catch(() => ({}));
      alert(err.message || "Gagal menghapus gambar.");
      return;
    }

    photos = photos.filter((p) => p.id !== targetId);
    closeDeleteModal();
    renderGallery();
  } catch (error) {
    alert("Terjadi kesalahan jaringan saat menghapus gambar.");
  }
}

function openFormModal(mode, id = null) {
  const modal = document.getElementById("formModal");
  const title = document.getElementById("formModalTitle");
  const urlInput = document.getElementById("photoUrl");
  const fileInput = document.getElementById("photoFile");
  const descInput = document.getElementById("photoDesc");
  const checkboxes = document.querySelectorAll("#tagCheckboxes input[type='checkbox']");

  fileInput.value = "";
  checkboxes.forEach((cb) => {
    cb.checked = false;
  });

  if (mode === "edit" && id !== null) {
    const photo = photos.find((p) => p.id === id);
    if (!photo) return;
    editTargetId = id;
    title.textContent = "Ubah Gambar";
    urlInput.value = photo.url;
    descInput.value = photo.desc;
    checkboxes.forEach((cb) => {
      if (photo.tags.includes(cb.value)) cb.checked = true;
    });
  } else {
    editTargetId = null;
    title.textContent = "Unggah Gambar Baru";
    urlInput.value = "";
    descInput.value = "";
  }

  updateCharCount();
  modal.classList.add("show");
}

function closeFormModal() {
  editTargetId = null;
  document.getElementById("formModal").classList.remove("show");
}

function updateCharCount() {
  const len = document.getElementById("photoDesc").value.length;
  document.getElementById("charCount").textContent = len;
}

function handleSavePhoto(e) {
  e.preventDefault();
  const desc = document.getElementById("photoDesc").value.trim();
  const urlInput = document.getElementById("photoUrl").value.trim();
  const fileInput = document.getElementById("photoFile");
  const selectedTags = Array.from(
    document.querySelectorAll("#tagCheckboxes input[type='checkbox']:checked")
  ).map((cb) => cb.value);

  if (selectedTags.length === 0) {
    alert("Pilih minimal satu tag untuk gambar.");
    return;
  }

  const submitToBackend = async (finalUrl) => {
    const payload = {
      id: editTargetId,
      title: desc,
      imagePath: finalUrl || "",
      tags: selectedTags
    };

    try {
      const res = await fetch("/api/profil/foto", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          ...getCsrfHeaders()
        },
        body: JSON.stringify(payload)
      });

      if (!res.ok) {
        const err = await res.json().catch(() => ({}));
        alert(err.message || "Gagal menyimpan gambar ke database.");
        return;
      }

      const saved = await res.json();

      if (editTargetId !== null) {
        const idx = photos.findIndex((p) => p.id === editTargetId);
        if (idx !== -1) {
          photos[idx].desc = saved.title || desc;
          photos[idx].tags = saved.tags || selectedTags;
          if (saved.imagePath) {
            photos[idx].url = saved.imagePath;
          } else if (finalUrl) {
            photos[idx].url = finalUrl;
          }
        }
      } else {
        photos.unshift({
          id: saved.id,
          desc: saved.title || desc,
          tags: saved.tags || selectedTags,
          url: saved.imagePath || finalUrl,
          createdAt: Number(saved.id) || Date.now()
        });
      }

      closeFormModal();
      renderGallery();
    } catch (error) {
      alert("Terjadi kesalahan jaringan saat menyimpan gambar.");
    }
  };

  if (fileInput.files && fileInput.files[0]) {
    const reader = new FileReader();
    reader.onload = (ev) => submitToBackend(ev.target.result);
    reader.readAsDataURL(fileInput.files[0]);
  } else {
    submitToBackend(urlInput);
  }
}

document.addEventListener("DOMContentLoaded", () => {
  document.addEventListener("click", () => {
    closeAllActionMenus();
  });

  document.getElementById("globalSearch").addEventListener("input", (e) => {
    syncSearch(e.target.value);
  });
  document.getElementById("globalSearch").addEventListener("keydown", (e) => {
    if (e.key === "Enter") {
      e.preventDefault();
      applyFilter();
    }
  });
  document.getElementById("sortOrder").addEventListener("change", applyFilter);

  document.getElementById("btnOpenUploadNav").addEventListener("click", () => openFormModal("add"));
  document.getElementById("tabPhotos").addEventListener("click", () => switchTab("photos"));
  document.getElementById("tabAbout").addEventListener("click", () => switchTab("about"));
  document.getElementById("btnLogout").addEventListener("click", () => {
    window.location.href = "/logout";
  });

  document.getElementById("btnCancelDelete").addEventListener("click", closeDeleteModal);
  document.getElementById("btnConfirmDelete").addEventListener("click", confirmDelete);

  document.getElementById("photoDesc").addEventListener("input", updateCharCount);
  document.getElementById("btnCancelForm").addEventListener("click", closeFormModal);
  document.getElementById("photoForm").addEventListener("submit", handleSavePhoto);

  renderGallery();

  const params = new URLSearchParams(window.location.search);
  if (params.get("upload") === "1") {
    switchTab("photos");
    openFormModal("add");
    if (window.history && window.history.replaceState) {
      window.history.replaceState({}, document.title, window.location.pathname);
    }
  }
});
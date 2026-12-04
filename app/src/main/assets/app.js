(function () {
  "use strict";

  const now = Date.now();

  const fallbackFriends = [
    { friendId: "usr_ayan", displayName: "Ayan Rahman", username: "ayan_rahman", connectxId: "CX-1904-DH", bio: "Android & Kotlin Engineer", avatarInitials: "AR", avatarColor: "#00B8FF", isOnline: true, lastSeenText: "Active now", relationship: "friend" },
    { friendId: "usr_nadia", displayName: "Nadia Karim", username: "nadia_k", connectxId: "CX-7350-CT", bio: "UI Designer", avatarInitials: "NK", avatarColor: "#00FF9D", isOnline: true, lastSeenText: "Active now", relationship: "friend" },
    { friendId: "usr_mehedi", displayName: "Mehedi Hasan", username: "mehedi_hx", connectxId: "CX-3381-KH", bio: "P2P Mesh Architect", avatarInitials: "MH", avatarColor: "#10B981", isOnline: true, lastSeenText: "Active now", relationship: "friend" },
    { friendId: "usr_sadia", displayName: "Sadia Islam", username: "sadia_i", connectxId: "CX-9034-RJ", bio: "Computer Science", avatarInitials: "SI", avatarColor: "#EC4899", isOnline: true, lastSeenText: "Active now", relationship: "friend" },
    { friendId: "usr_imran", displayName: "Imran Chowdhury", username: "imran_ch", connectxId: "CX-2745-MY", bio: "Embedded IoT", avatarInitials: "IC", avatarColor: "#38BDF8", isOnline: true, lastSeenText: "Active now", relationship: "friend" },
    { friendId: "usr_tanvir", displayName: "Tanvir Hasan", username: "tanvir_h", connectxId: "CX-6112-SY", bio: "Field Photographer", avatarInitials: "TH", avatarColor: "#6366F1", isOnline: false, lastSeenText: "12m ago", relationship: "friend" },
    { friendId: "usr_farhana", displayName: "Farhana Akter", username: "farhana_a", connectxId: "CX-8420-BR", bio: "Product Lead", avatarInitials: "FA", avatarColor: "#F59E0B", isOnline: false, lastSeenText: "38m ago", relationship: "friend" },
    { friendId: "usr_zoya", displayName: "Zoya Tabassum", username: "zoya_t", connectxId: "CX-5198-DH", bio: "Mobile QA", avatarInitials: "ZT", avatarColor: "#A855F7", isOnline: false, lastSeenText: "1h ago", relationship: "friend" },
    { friendId: "usr_rafi", displayName: "Rafi Ahmed", username: "rafi_dev", connectxId: "CX-5509-KH", bio: "Friend Request", avatarInitials: "RA", avatarColor: "#FB7185", isOnline: true, lastSeenText: "Active now", relationship: "pending_incoming" }
  ];

  const fallbackConversations = [
    { chatId: "chat_ayan", title: "Ayan Rahman", username: "ayan_rahman", avatarInitials: "AR", avatarColor: "#00B8FF", isGroup: false, isOnline: true, lastSeenText: "Active now", lastMessage: "Nearby P2P_CLUSTER bridge is ready for testing!", lastMessageTime: now - 90000, unreadCount: 2, memberCount: 2 },
    { chatId: "chat_nadia", title: "Nadia Karim", username: "nadia_k", avatarInitials: "NK", avatarColor: "#00FF9D", isGroup: false, isOnline: true, lastSeenText: "Active now", lastMessage: "কেমন আছো? ConnectX থিমটা দারুণ লাগছে!", lastMessageTime: now - 320000, unreadCount: 1, memberCount: 2 },
    { chatId: "grp_dev_mesh", title: "ConnectX Core Group", username: "group_mesh", avatarInitials: "CX", avatarColor: "#8B5CF6", isGroup: true, isOnline: true, lastSeenText: "5 members • Admin: You", lastMessage: "Sadia: File sharing & voice memo UI check complete.", lastMessageTime: now - 780000, unreadCount: 3, memberCount: 5 },
    { chatId: "chat_mehedi", title: "Mehedi Hasan", username: "mehedi_hx", avatarInitials: "MH", avatarColor: "#10B981", isGroup: false, isOnline: true, lastSeenText: "Active now", lastMessage: "Verified identity handshake succeeded on Bluetooth.", lastMessageTime: now - 1400000, unreadCount: 0, memberCount: 2 },
    { chatId: "chat_sadia", title: "Sadia Islam", username: "sadia_i", avatarInitials: "SI", avatarColor: "#EC4899", isGroup: false, isOnline: true, lastSeenText: "Active now", lastMessage: "বাংলা ও ইংরেজি দুটোতেই সুন্দরভাবে কাজ করছে।", lastMessageTime: now - 2300000, unreadCount: 1, memberCount: 2 },
    { chatId: "chat_tanvir", title: "Tanvir Hasan", username: "tanvir_h", avatarInitials: "TH", avatarColor: "#6366F1", isGroup: false, isOnline: false, lastSeenText: "Last seen 12m ago", lastMessage: "Send the doc when you have signal or nearby link.", lastMessageTime: now - 3600000, unreadCount: 0, memberCount: 2 },
    { chatId: "chat_farhana", title: "Farhana Akter", username: "farhana_a", avatarInitials: "FA", avatarColor: "#F59E0B", isGroup: false, isOnline: false, lastSeenText: "Last seen 38m ago", lastMessage: "Let's review the release APK checklist tonight.", lastMessageTime: now - 5400000, unreadCount: 0, memberCount: 2 },
    { chatId: "chat_imran", title: "Imran Chowdhury", username: "imran_ch", avatarInitials: "IC", avatarColor: "#38BDF8", isGroup: false, isOnline: true, lastSeenText: "Active now", lastMessage: "Testing Wi-Fi Direct range between two Android 14 devices.", lastMessageTime: now - 7200000, unreadCount: 0, memberCount: 2 },
    { chatId: "chat_zoya", title: "Zoya Tabassum", username: "zoya_t", avatarInitials: "ZT", avatarColor: "#A855F7", isGroup: false, isOnline: false, lastSeenText: "Last seen 1h ago", lastMessage: "All 8 conversation threads synced to Room cache!", lastMessageTime: now - 10800000, unreadCount: 0, memberCount: 2 },
    { chatId: "grp_dhaka_nearby", title: "Dhaka Nearby Mesh", username: "dhaka_mesh", avatarInitials: "DM", avatarColor: "#06B6D4", isGroup: true, isOnline: true, lastSeenText: "Offline P2P_CLUSTER Group", lastMessage: "Imran: Ready for offline multi-device relay.", lastMessageTime: now - 14400000, unreadCount: 0, memberCount: 4 }
  ];

  const i18n = {
    en: {
      nearbyReadyChip: "Nearby P2P",
      searchPlaceholder: "Search friends, chats, or ConnectX ID...",
      filterChatsPlaceholder: "Filter conversations or groups...",
      activeNowTitle: "Active Now",
      newGroupBtn: "+ Groups",
      newGroupSub: "Online & mesh chat",
      scanNearbyBtn: "Nearby Radar",
      scanNearbySub: "Offline P2P_CLUSTER",
      recentChatsTitle: "Recent Conversations",
      seeAll: "See all",
      filterAll: "All",
      filterUnread: "Unread",
      filterGroups: "Groups",
      filterOnline: "Online",
      newGroupShort: "+ Create Group",
      createGroupTitle: "Create Group Chat",
      cancel: "Cancel",
      createGroupSubmit: "Create Group",
      allConversationsTitle: "Messages & Groups",
      nearbyEyebrow: "GOOGLE NEARBY CONNECTIONS • P2P_CLUSTER",
      nearbyTitle: "Offline Nearby Radar",
      nearbySub: "Discover and exchange messages directly with nearby Android phones running ConnectX without internet.",
      startScan: "Start Scan",
      stopScan: "Stop Scan",
      advertiseBtn: "Advertise",
      discoveredPeersTitle: "Nearby Devices",
      nearbyMeshTitle: "Offline Group Broadcast",
      sendBtn: "Send",
      nearbyHwTitle: "Hardware & Permissions",
      grantBtn: "Request",
      granted: "Granted",
      notGranted: "Not Granted",
      addFriendTitle: "Add Friend by ConnectX ID",
      addBtn: "Add",
      friendsTabAll: "Friends",
      friendsTabRequests: "Requests",
      friendsTabBlocked: "Blocked",
      friendsDirectoryTitle: "Contacts Directory",
      appearanceTitle: "Appearance & Language",
      switchThemeBtn: "Switch Dark / Light",
      switchLangBtn: "EN / বাংলা",
      editProfileTitle: "Edit Profile",
      displayNameLabel: "Display Name",
      usernameLabel: "Username",
      bioLabel: "Bio",
      statusLabel: "Status",
      saveProfileBtn: "Save Profile",
      permissionsTitle: "Permissions & Native Bridge",
      permNearby: "Nearby Devices & Bluetooth",
      permCamera: "Camera",
      permMic: "Microphone",
      permNotif: "Notifications",
      deviceSpecTitle: "Device & App Info",
      messagePlaceholder: "Type a message...",
      navHome: "Home",
      navChats: "Chats",
      navNearby: "Nearby",
      navFriends: "Friends",
      navProfile: "Profile",
      statusOnline: "Online",
      statusOffline: "Offline • Nearby Ready",
      noPeersNote: "Listening for real ConnectX phones nearby. Only verified ConnectX devices advertising the service will appear here.",
      noMeshLogs: "No offline nearby broadcasts yet. Connect to a nearby phone to exchange messages without internet."
    },
    bn: {
      nearbyReadyChip: "নিয়ারবাই P2P",
      searchPlaceholder: "বন্ধু, চ্যাট বা ConnectX আইডি খুঁজুন...",
      filterChatsPlaceholder: "কথোপকথন বা গ্রুপ খুঁজুন...",
      activeNowTitle: "সক্রিয় বন্ধুরা",
      newGroupBtn: "+ গ্রুপ",
      newGroupSub: "অনলাইন ও মেশ চ্যাট",
      scanNearbyBtn: "নিয়ারবাই রাডার",
      scanNearbySub: "অফলাইন P2P_CLUSTER",
      recentChatsTitle: "সাম্প্রতিক কথোপকথন",
      seeAll: "সব দেখুন",
      filterAll: "সব",
      filterUnread: "অপঠিত",
      filterGroups: "গ্রুপ",
      filterOnline: "অনলাইন",
      newGroupShort: "+ নতুন গ্রুপ",
      createGroupTitle: "নতুন গ্রুপ তৈরি করুন",
      cancel: "বাতিল",
      createGroupSubmit: "গ্রুপ তৈরি করুন",
      allConversationsTitle: "মেসেজ ও গ্রুপ",
      nearbyEyebrow: "GOOGLE NEARBY CONNECTIONS • P2P_CLUSTER",
      nearbyTitle: "অফলাইন নিয়ারবাই রাডার",
      nearbySub: "ইন্টারনেট ছাড়াই আশেপাশের ConnectX অ্যান্ড্রয়েড ফোনের সাথে সরাসরি যুক্ত হোন এবং মেসেজ পাঠান।",
      startScan: "স্ক্যান শুরু",
      stopScan: "স্ক্যান বন্ধ",
      advertiseBtn: "দৃশ্যমান হোন",
      discoveredPeersTitle: "কাছাকাছি ডিভাইস",
      nearbyMeshTitle: "অফলাইন গ্রুপ ব্রডকাস্ট",
      sendBtn: "পাঠান",
      nearbyHwTitle: "হার্ডওয়্যার ও অনুমতি",
      grantBtn: "অনুমতি নিন",
      granted: "অনুমোদিত",
      notGranted: "অনুমোদিত নয়",
      addFriendTitle: "ConnectX আইডি দিয়ে বন্ধু যোগ করুন",
      addBtn: "যোগ করুন",
      friendsTabAll: "বন্ধুরা",
      friendsTabRequests: "অনুরোধ",
      friendsTabBlocked: "ব্লক তালিকা",
      friendsDirectoryTitle: "যোগাযোগ তালিকা",
      appearanceTitle: "থিম ও ভাষা",
      switchThemeBtn: "ডার্ক / লাইট থিম",
      switchLangBtn: "EN / বাংলা",
      editProfileTitle: "প্রোফাইল সম্পাদনা",
      displayNameLabel: "নাম",
      usernameLabel: "ইউজারনেম",
      bioLabel: "বায়ো",
      statusLabel: "স্ট্যাটাস",
      saveProfileBtn: "সংরক্ষণ করুন",
      permissionsTitle: "অনুমতি ও নেটিভ ব্রিজ",
      permNearby: "নিয়ারবাই ডিভাইস ও ব্লুটুথ",
      permCamera: "ক্যামেরা",
      permMic: "মাইক্রোফোন",
      permNotif: "নোটিফিকেশন",
      deviceSpecTitle: "ডিভাইস ও অ্যাপ তথ্য",
      messagePlaceholder: "মেসেজ লিখুন...",
      navHome: "হোম",
      navChats: "চ্যাট",
      navNearby: "নিয়ারবাই",
      navFriends: "বন্ধু",
      navProfile: "প্রোফাইল",
      statusOnline: "অনলাইন",
      statusOffline: "অফলাইন • নিয়ারবাই প্রস্তুত",
      noPeersNote: "কাছাকাছি থাকা আসল ConnectX ডিভাইস খোঁজা হচ্ছে। শুধুমাত্র সক্রিয় ConnectX ডিভাইস এখানে দেখাবে।",
      noMeshLogs: "এখনও কোনো অফলাইন ব্রডকাস্ট নেই। ইন্টারনেট ছাড়া মেসেজ পাঠাতে কাছাকাছি ডিভাইসে যুক্ত হোন।"
    }
  };

  const state = {
    lang: "en",
    theme: "dark",
    activeTab: "home",
    chatFilter: "all",
    friendFilter: "friend",
    homeSearch: "",
    chatsSearch: "",
    friendsSearch: "",
    activeChatId: null,
    replyToText: "",
    selectedGroupMembers: new Set(["usr_ayan", "usr_nadia"]),
    deviceInfo: { online: true, transport: "wifi", permissions: {} },
    nearbyCapabilities: { strategy: "P2P_CLUSTER" },
    nearbyState: { isAdvertising: false, isDiscovering: false, lastError: "", peers: [] },
    nearbyLogs: [],
    profile: {
      uid: "local_me",
      displayName: "Tariqul Islam",
      username: "tariqul_cx",
      connectxId: "CX-4821-BD",
      bio: "Building resilient online & offline networks on ConnectX.",
      avatarColor: "#00C896",
      statusText: "Available • Online & Nearby Ready"
    },
    conversations: fallbackConversations.slice(),
    friends: fallbackFriends.slice(),
    messagesByChat: {}
  };

  function hasNative() {
    return typeof window.ConnectXNative !== "undefined";
  }

  function callNative(methodName) {
    if (!hasNative()) return null;
    try {
      const fn = window.ConnectXNative[methodName];
      if (typeof fn !== "function") return null;
      const args = Array.prototype.slice.call(arguments, 1);
      return fn.apply(window.ConnectXNative, args);
    } catch (_) {
      return null;
    }
  }

  function safeParse(raw, fallback) {
    try {
      return raw ? JSON.parse(raw) : fallback;
    } catch (_) {
      return fallback;
    }
  }

  function initialsOf(name) {
    const parts = String(name || "CX").trim().split(/\s+/).filter(Boolean);
    if (parts.length === 0) return "CX";
    if (parts.length === 1) return parts[0].slice(0, 2).toUpperCase();
    return (parts[0][0] + parts[1][0]).toUpperCase();
  }

  function formatTime(ts) {
    if (!ts) return "";
    const d = new Date(ts);
    const hrs = d.getHours();
    const mins = String(d.getMinutes()).padStart(2, "0");
    const ampm = hrs >= 12 ? "PM" : "AM";
    return (hrs % 12 || 12) + ":" + mins + " " + ampm;
  }

  function createAvatarEl(initials, color, isOnline, extraClass) {
    const div = document.createElement("div");
    div.className = "avatar" + (extraClass ? " " + extraClass : "");
    div.style.backgroundColor = color || "#00B8FF";
    div.textContent = initials || "CX";
    if (typeof isOnline === "boolean") {
      const dot = document.createElement("span");
      dot.className = "online-dot" + (isOnline ? " online" : "");
      div.appendChild(dot);
    }
    return div;
  }

  function applyTheme() {
    const isLight = state.theme === "light";
    document.documentElement.setAttribute("data-theme", isLight ? "light" : "dark");
    const sun = document.getElementById("themeIconSun");
    const moon = document.getElementById("themeIconMoon");
    if (sun) sun.classList.toggle("hidden", !isLight);
    if (moon) moon.classList.toggle("hidden", isLight);
  }

  function applyTranslations() {
    const dict = i18n[state.lang] || i18n.en;
    document.querySelectorAll("[data-i18n]").forEach((el) => {
      const key = el.getAttribute("data-i18n");
      if (dict[key]) el.textContent = dict[key];
    });
    document.querySelectorAll("[data-i18n-placeholder]").forEach((el) => {
      const key = el.getAttribute("data-i18n-placeholder");
      if (dict[key]) el.setAttribute("placeholder", dict[key]);
    });
    renderNetworkBadge();
    renderPermissions();
  }

  function renderNetworkBadge() {
    const dict = i18n[state.lang] || i18n.en;
    const badge = document.getElementById("statusBadge");
    if (!badge) return;
    badge.classList.remove("status-online", "status-offline");
    if (state.deviceInfo.online) {
      badge.classList.add("status-online");
      const t = state.deviceInfo.transport && state.deviceInfo.transport !== "none"
        ? " (" + String(state.deviceInfo.transport).toUpperCase() + ")"
        : "";
      badge.textContent = dict.statusOnline + t;
    } else {
      badge.classList.add("status-offline");
      badge.textContent = dict.statusOffline;
    }
  }

  function renderProfileBannerAndTab() {
    const p = state.profile;
    const initials = initialsOf(p.displayName);

    const homeAvatar = document.getElementById("homeMeAvatar");
    if (homeAvatar) {
      homeAvatar.textContent = "";
      homeAvatar.style.backgroundColor = p.avatarColor || "#00C896";
      homeAvatar.appendChild(document.createTextNode(initials));
      const dot = document.createElement("span");
      dot.className = "online-dot online";
      homeAvatar.appendChild(dot);
    }
    const homeName = document.getElementById("homeMeName");
    if (homeName) homeName.textContent = p.displayName;
    const homeSub = document.getElementById("homeMeSub");
    if (homeSub) homeSub.textContent = "@" + p.username + " • " + p.connectxId;

    const profAvatar = document.getElementById("profileAvatar");
    if (profAvatar) {
      profAvatar.textContent = "";
      profAvatar.style.backgroundColor = p.avatarColor || "#00C896";
      profAvatar.appendChild(document.createTextNode(initials));
      const dot = document.createElement("span");
      dot.className = "online-dot online";
      profAvatar.appendChild(dot);
    }
    const profName = document.getElementById("profileDisplayName");
    if (profName) profName.textContent = p.displayName;
    const profUser = document.getElementById("profileUsernameLine");
    if (profUser) profUser.textContent = "@" + p.username + " • " + p.connectxId;
    const profBio = document.getElementById("profileBioLine");
    if (profBio) profBio.textContent = p.bio;

    const inName = document.getElementById("editDisplayName");
    if (inName && document.activeElement !== inName) inName.value = p.displayName;
    const inUser = document.getElementById("editUsername");
    if (inUser && document.activeElement !== inUser) inUser.value = p.username;
    const inBio = document.getElementById("editBio");
    if (inBio && document.activeElement !== inBio) inBio.value = p.bio;
    const inStatus = document.getElementById("editStatus");
    if (inStatus && document.activeElement !== inStatus) inStatus.value = p.statusText || "";

    const totalUnread = state.conversations.reduce((sum, c) => sum + (Number(c.unreadCount) || 0), 0);
    ["unreadTotalBadge", "navChatsBadge"].forEach((id) => {
      const pill = document.getElementById(id);
      if (pill) {
        pill.textContent = String(totalUnread);
        pill.classList.toggle("hidden", totalUnread <= 0);
      }
    });
  }

  function renderActiveFriendsStrip() {
    const strip = document.getElementById("activeFriendsStrip");
    const countLabel = document.getElementById("activeCountLabel");
    if (!strip) return;
    strip.textContent = "";

    const onlineFriends = state.friends.filter((f) => f.relationship === "friend" && f.isOnline);
    if (countLabel) countLabel.textContent = onlineFriends.length + " online";

    onlineFriends.forEach((friend) => {
      const btn = document.createElement("button");
      btn.className = "story-item";
      btn.type = "button";

      const ring = document.createElement("div");
      ring.className = "story-ring";
      ring.appendChild(createAvatarEl(friend.avatarInitials, friend.avatarColor, true));

      const label = document.createElement("span");
      label.className = "story-name";
      label.textContent = friend.displayName.split(" ")[0];

      btn.appendChild(ring);
      btn.appendChild(label);
      btn.addEventListener("click", () => openDirectChatWithFriend(friend.friendId));
      strip.appendChild(btn);
    });
  }

  function buildConversationCard(conv) {
    const btn = document.createElement("button");
    btn.className = "chat-card";
    btn.type = "button";

    btn.appendChild(createAvatarEl(conv.avatarInitials, conv.avatarColor, conv.isOnline));

    const body = document.createElement("div");
    body.className = "chat-card-body";

    const top = document.createElement("div");
    top.className = "chat-card-top";

    const name = document.createElement("span");
    name.className = "chat-name";
    name.textContent = conv.title + (conv.isGroup ? " • Group" : "");

    const time = document.createElement("span");
    time.className = "chat-time";
    time.textContent = formatTime(conv.lastMessageTime);

    top.appendChild(name);
    top.appendChild(time);

    const bottom = document.createElement("div");
    bottom.className = "chat-card-bottom";

    const preview = document.createElement("span");
    preview.className = "chat-preview" + (conv.unreadCount > 0 ? " unread" : "");
    preview.textContent = conv.lastMessage || ("@" + conv.username);

    bottom.appendChild(preview);

    if (conv.unreadCount > 0) {
      const badge = document.createElement("span");
      badge.className = "unread-badge";
      badge.textContent = String(conv.unreadCount);
      bottom.appendChild(badge);
    }

    body.appendChild(top);
    body.appendChild(bottom);
    btn.appendChild(body);
    btn.addEventListener("click", () => openChatRoom(conv.chatId));
    return btn;
  }

  function renderConversations() {
    const homeList = document.getElementById("homeConversationList");
    const chatsList = document.getElementById("chatsConversationList");
    const chatsCount = document.getElementById("chatsCountLabel");

    const homeQuery = state.homeSearch.trim().toLowerCase();
    const homeFiltered = state.conversations.filter((c) => {
      if (!homeQuery) return true;
      return c.title.toLowerCase().includes(homeQuery) ||
        c.username.toLowerCase().includes(homeQuery) ||
        (c.lastMessage || "").toLowerCase().includes(homeQuery);
    });

    if (homeList) {
      homeList.textContent = "";
      if (homeFiltered.length === 0) {
        const empty = document.createElement("div");
        empty.className = "empty-note";
        empty.textContent = "No matching conversations.";
        homeList.appendChild(empty);
      } else {
        homeFiltered.forEach((c) => homeList.appendChild(buildConversationCard(c)));
      }
    }

    const chatsQuery = state.chatsSearch.trim().toLowerCase();
    const chatsFiltered = state.conversations.filter((c) => {
      if (state.chatFilter === "unread" && !(c.unreadCount > 0)) return false;
      if (state.chatFilter === "groups" && !c.isGroup) return false;
      if (state.chatFilter === "online" && !c.isOnline) return false;
      if (!chatsQuery) return true;
      return c.title.toLowerCase().includes(chatsQuery) ||
        c.username.toLowerCase().includes(chatsQuery) ||
        (c.lastMessage || "").toLowerCase().includes(chatsQuery);
    });

    if (chatsCount) chatsCount.textContent = String(chatsFiltered.length);
    if (chatsList) {
      chatsList.textContent = "";
      if (chatsFiltered.length === 0) {
        const empty = document.createElement("div");
        empty.className = "empty-note";
        empty.textContent = "No conversations match this filter.";
        chatsList.appendChild(empty);
      } else {
        chatsFiltered.forEach((c) => chatsList.appendChild(buildConversationCard(c)));
      }
    }

    renderGroupMemberPicker();
  }

  function renderGroupMemberPicker() {
    const picker = document.getElementById("groupMemberPicker");
    if (!picker) return;
    picker.textContent = "";
    state.friends.filter((f) => f.relationship === "friend").forEach((friend) => {
      const pill = document.createElement("button");
      pill.type = "button";
      const isSelected = state.selectedGroupMembers.has(friend.friendId);
      pill.className = "member-pill" + (isSelected ? " selected" : "");
      pill.textContent = (isSelected ? "✓ " : "+ ") + friend.displayName.split(" ")[0];
      pill.addEventListener("click", () => {
        if (state.selectedGroupMembers.has(friend.friendId)) {
          state.selectedGroupMembers.delete(friend.friendId);
        } else {
          state.selectedGroupMembers.add(friend.friendId);
        }
        renderGroupMemberPicker();
      });
      picker.appendChild(pill);
    });
  }

  function renderFriends() {
    const list = document.getElementById("friendsList");
    const countLabel = document.getElementById("friendsCountLabel");
    if (!list) return;

    const query = state.friendsSearch.trim().toLowerCase();
    const filtered = state.friends.filter((f) => {
      if (f.relationship !== state.friendFilter) return false;
      if (!query) return true;
      return f.displayName.toLowerCase().includes(query) ||
        f.username.toLowerCase().includes(query) ||
        f.connectxId.toLowerCase().includes(query);
    });

    if (countLabel) countLabel.textContent = String(filtered.length);
    list.textContent = "";

    if (filtered.length === 0) {
      const empty = document.createElement("div");
      empty.className = "empty-note";
      empty.textContent = "No contacts in this category.";
      list.appendChild(empty);
      return;
    }

    filtered.forEach((friend) => {
      const card = document.createElement("div");
      card.className = "peer-card";

      const top = document.createElement("div");
      top.className = "peer-top";

      const left = document.createElement("div");
      left.className = "profile-banner-left";
      left.appendChild(createAvatarEl(friend.avatarInitials, friend.avatarColor, friend.isOnline));

      const meta = document.createElement("div");
      const name = document.createElement("div");
      name.className = "chat-name";
      name.textContent = friend.displayName;
      const sub = document.createElement("div");
      sub.className = "banner-sub";
      sub.textContent = "@" + friend.username + " • " + friend.connectxId + " • " + friend.lastSeenText;
      meta.appendChild(name);
      meta.appendChild(sub);

      left.appendChild(meta);
      top.appendChild(left);
      card.appendChild(top);

      const actions = document.createElement("div");
      actions.className = "peer-actions";

      if (friend.relationship === "friend") {
        const msgBtn = document.createElement("button");
        msgBtn.className = "primary-btn compact-btn";
        msgBtn.type = "button";
        msgBtn.textContent = state.lang === "bn" ? "মেসেজ" : "Message";
        msgBtn.addEventListener("click", () => openDirectChatWithFriend(friend.friendId));
        actions.appendChild(msgBtn);

        const blockBtn = document.createElement("button");
        blockBtn.className = "danger-btn";
        blockBtn.type = "button";
        blockBtn.textContent = state.lang === "bn" ? "ব্লক" : "Block";
        blockBtn.addEventListener("click", () => performFriendAction(friend.friendId, "block"));
        actions.appendChild(blockBtn);
      } else if (friend.relationship === "pending_incoming") {
        const accBtn = document.createElement("button");
        accBtn.className = "primary-btn compact-btn";
        accBtn.type = "button";
        accBtn.textContent = state.lang === "bn" ? "গ্রহণ" : "Accept";
        accBtn.addEventListener("click", () => performFriendAction(friend.friendId, "accept"));
        actions.appendChild(accBtn);

        const rejBtn = document.createElement("button");
        rejBtn.className = "danger-btn";
        rejBtn.type = "button";
        rejBtn.textContent = state.lang === "bn" ? "বাতিল" : "Reject";
        rejBtn.addEventListener("click", () => performFriendAction(friend.friendId, "reject"));
        actions.appendChild(rejBtn);
      } else if (friend.relationship === "blocked") {
        const unbBtn = document.createElement("button");
        unbBtn.className = "secondary-btn compact-btn";
        unbBtn.type = "button";
        unbBtn.textContent = state.lang === "bn" ? "আনব্লক" : "Unblock";
        unbBtn.addEventListener("click", () => performFriendAction(friend.friendId, "unblock"));
        actions.appendChild(unbBtn);
      }

      card.appendChild(actions);
      list.appendChild(card);
    });
  }

  function renderNearby() {
    const dict = i18n[state.lang] || i18n.en;
    const ns = state.nearbyState || { peers: [] };
    const peers = ns.peers || [];

    const pill = document.getElementById("nearbyEnginePill");
    if (pill) {
      const parts = [];
      if (ns.isDiscovering) parts.push("Scanning");
      if (ns.isAdvertising) parts.push("Advertising");
      pill.textContent = parts.length ? parts.join(" + ") : "Idle";
    }

    const errBox = document.getElementById("nearbyErrorBanner");
    if (errBox) {
      errBox.textContent = ns.lastError || "";
      errBox.classList.toggle("hidden", !ns.lastError);
    }

    const advBtn = document.getElementById("btnToggleAdvertise");
    if (advBtn) {
      advBtn.textContent = ns.isAdvertising
        ? (state.lang === "bn" ? "দৃশ্যমান বন্ধ" : "Stop Advertise")
        : dict.advertiseBtn;
    }

    const peerCount = document.getElementById("nearbyPeerCount");
    if (peerCount) peerCount.textContent = peers.length + " found";

    const connectedCount = document.getElementById("nearbyConnectedCount");
    const connectedPeers = peers.filter((p) => p.status === "connected");
    if (connectedCount) connectedCount.textContent = connectedPeers.length + " connected";

    const list = document.getElementById("nearbyPeersList");
    if (list) {
      list.textContent = "";
      if (peers.length === 0) {
        const note = document.createElement("div");
        note.className = "empty-note";
        note.textContent = dict.noPeersNote;
        list.appendChild(note);
      } else {
        peers.forEach((peer) => {
          const card = document.createElement("div");
          card.className = "peer-card";

          const top = document.createElement("div");
          top.className = "peer-top";

          const left = document.createElement("div");
          left.className = "profile-banner-left";
          left.appendChild(createAvatarEl(initialsOf(peer.endpointName), "#00B8FF", peer.status === "connected"));

          const meta = document.createElement("div");
          const name = document.createElement("div");
          name.className = "chat-name";
          name.textContent = peer.endpointName + (peer.verified ? " ✓" : "");
          const sub = document.createElement("div");
          sub.className = "banner-sub";
          sub.textContent = "Status: " + peer.status + (peer.authDigits ? " • Code: " + peer.authDigits : "");
          meta.appendChild(name);
          meta.appendChild(sub);

          left.appendChild(meta);
          top.appendChild(left);
          card.appendChild(top);

          const actions = document.createElement("div");
          actions.className = "peer-actions";

          if (peer.status === "discovered") {
            const cBtn = document.createElement("button");
            cBtn.className = "primary-btn compact-btn";
            cBtn.type = "button";
            cBtn.textContent = "Connect";
            cBtn.addEventListener("click", () => callNative("connectNearbyPeer", peer.endpointId));
            actions.appendChild(cBtn);
          } else if (peer.status === "incoming_request") {
            const aBtn = document.createElement("button");
            aBtn.className = "primary-btn compact-btn";
            aBtn.type = "button";
            aBtn.textContent = "Accept";
            aBtn.addEventListener("click", () => callNative("acceptNearbyPeer", peer.endpointId));
            actions.appendChild(aBtn);

            const rBtn = document.createElement("button");
            rBtn.className = "danger-btn";
            rBtn.type = "button";
            rBtn.textContent = "Reject";
            rBtn.addEventListener("click", () => callNative("rejectNearbyPeer", peer.endpointId));
            actions.appendChild(rBtn);
          } else if (peer.status === "connected") {
            const chatBtn = document.createElement("button");
            chatBtn.className = "primary-btn compact-btn";
            chatBtn.type = "button";
            chatBtn.textContent = "Message";
            chatBtn.addEventListener("click", () => openNearbyChat(peer));
            actions.appendChild(chatBtn);

            const dBtn = document.createElement("button");
            dBtn.className = "danger-btn";
            dBtn.type = "button";
            dBtn.textContent = "Disconnect";
            dBtn.addEventListener("click", () => callNative("disconnectNearbyPeer", peer.endpointId));
            actions.appendChild(dBtn);
          }

          card.appendChild(actions);
          list.appendChild(card);
        });
      }
    }

    const logBox = document.getElementById("nearbyMessagesLog");
    if (logBox) {
      logBox.textContent = "";
      if (state.nearbyLogs.length === 0) {
        logBox.textContent = dict.noMeshLogs;
      } else {
        state.nearbyLogs.forEach((entry) => {
          const line = document.createElement("div");
          line.textContent = "[" + formatTime(entry.timestamp) + "] " + entry.senderName + ": " + entry.text;
          logBox.appendChild(line);
        });
      }
    }

    const hw = state.nearbyCapabilities || {};
    renderKeyValueList("nearbyCapabilitiesList", [
      ["Strategy", hw.strategy || "P2P_CLUSTER"],
      ["Bluetooth Hardware", hw.bluetoothSupported ? "Supported" : "Unavailable"],
      ["Bluetooth Radio", hw.bluetoothEnabled ? "On" : "Off / Unknown"],
      ["Wi-Fi Direct", hw.wifiDirectSupported ? "Supported" : "Unavailable"],
      ["Play Services Nearby", hw.playServicesAvailable ? "Ready" : "Unavailable"],
      ["Nearby Permissions", hw.nearbyPermissionGranted ? "Granted" : "Required"]
    ]);
  }

  function renderPermissions() {
    const dict = i18n[state.lang] || i18n.en;
    const perms = state.deviceInfo.permissions || {};
    [
      ["permNearbyState", Boolean(perms.nearby)],
      ["permCameraState", Boolean(perms.camera)],
      ["permMicState", Boolean(perms.microphone)],
      ["permNotifState", Boolean(perms.notifications)]
    ].forEach(([id, ok]) => {
      const el = document.getElementById(id);
      if (!el) return;
      el.textContent = ok ? dict.granted : dict.notGranted;
      el.classList.toggle("granted", ok);
      el.classList.toggle("denied", !ok);
    });
  }

  function renderKeyValueList(containerId, rows) {
    const box = document.getElementById(containerId);
    if (!box) return;
    box.textContent = "";
    rows.forEach(([k, v]) => {
      const row = document.createElement("div");
      row.className = "kv-row";
      const kSpan = document.createElement("span");
      kSpan.className = "kv-key";
      kSpan.textContent = k;
      const vSpan = document.createElement("span");
      vSpan.className = "kv-val";
      vSpan.textContent = String(v);
      row.appendChild(kSpan);
      row.appendChild(vSpan);
      box.appendChild(row);
    });
  }

  function renderDeviceSpecs() {
    const info = state.deviceInfo || {};
    renderKeyValueList("deviceSpecsList", [
      ["Device", (info.manufacturer || "Android") + " " + (info.model || "Device")],
      ["OS Version", "Android " + (info.androidVersion || "11+") + " (API " + (info.sdkInt || "30+") + ")"],
      ["App Version", info.appVersion || "1.0"],
      ["Theme", state.theme === "light" ? "Light" : "Dark"],
      ["Language", state.lang === "bn" ? "বাংলা (BN)" : "English (EN)"],
      ["Network Link", info.online ? "Online (" + info.transport + ")" : "Offline"]
    ]);
  }

  function switchTab(tabName) {
    state.activeTab = tabName;
    state.activeChatId = null;

    document.getElementById("chat-room-view").classList.remove("active");
    document.getElementById("bottomNav").classList.remove("hidden");

    document.querySelectorAll(".nav-item").forEach((b) => {
      b.classList.toggle("active", b.getAttribute("data-tab") === tabName);
    });

    ["home", "chats", "nearby", "friends", "profile"].forEach((t) => {
      const panel = document.getElementById("tab-" + t);
      if (panel) panel.classList.toggle("active", t === tabName);
    });

    window.scrollTo(0, 0);
  }

  function openChatRoom(chatId) {
    const conv = state.conversations.find((c) => c.chatId === chatId);
    if (!conv) return;

    state.activeChatId = chatId;
    state.replyToText = "";
    document.getElementById("replyPreviewBar").classList.add("hidden");

    callNative("markChatRead", chatId);
    const nativeMsgs = safeParse(callNative("getMessages", chatId), null);
    if (Array.isArray(nativeMsgs) && nativeMsgs.length > 0) {
      state.messagesByChat[chatId] = nativeMsgs;
    } else if (!state.messagesByChat[chatId]) {
      state.messagesByChat[chatId] = [
        {
          messageId: "seed_" + chatId,
          chatId: chatId,
          senderId: conv.chatId,
          senderName: conv.title,
          text: conv.lastMessage || "Hello on ConnectX!",
          status: "read",
          timestamp: conv.lastMessageTime || Date.now()
        }
      ];
    }

    conv.unreadCount = 0;

    document.querySelectorAll(".tab-panel").forEach((p) => p.classList.remove("active"));
    document.getElementById("chat-room-view").classList.add("active");
    document.getElementById("bottomNav").classList.add("hidden");

    const avatar = document.getElementById("roomAvatar");
    avatar.textContent = "";
    avatar.style.backgroundColor = conv.avatarColor || "#00B8FF";
    avatar.appendChild(document.createTextNode(conv.avatarInitials || "CX"));
    const dot = document.createElement("span");
    dot.className = "online-dot" + (conv.isOnline ? " online" : "");
    avatar.appendChild(dot);

    document.getElementById("roomTitle").textContent = conv.title;
    document.getElementById("roomSub").textContent = conv.isOnline
      ? (conv.isGroup ? conv.lastSeenText : "Active now")
      : (conv.lastSeenText || "Offline • Queued locally");

    renderChatMessages();
    renderConversations();
    renderProfileBannerAndTab();
    window.scrollTo(0, 0);
  }

  function openDirectChatWithFriend(friendId) {
    const conv = safeParse(callNative("openOrCreateDirectChat", friendId), null);
    if (conv && conv.chatId) {
      if (!state.conversations.some((c) => c.chatId === conv.chatId)) {
        state.conversations.unshift(conv);
      }
      openChatRoom(conv.chatId);
      return;
    }
    const friend = state.friends.find((f) => f.friendId === friendId);
    if (!friend) return;
    const chatId = "chat_" + friend.friendId.replace(/^usr_/, "");
    let localConv = state.conversations.find((c) => c.chatId === chatId);
    if (!localConv) {
      localConv = {
        chatId: chatId,
        title: friend.displayName,
        username: friend.username,
        avatarInitials: friend.avatarInitials,
        avatarColor: friend.avatarColor,
        isGroup: false,
        isOnline: friend.isOnline,
        lastSeenText: friend.lastSeenText,
        lastMessage: "Start a conversation with " + friend.displayName,
        lastMessageTime: Date.now(),
        unreadCount: 0
      };
      state.conversations.unshift(localConv);
    }
    openChatRoom(localConv.chatId);
  }

  function openNearbyChat(peer) {
    const chatId = "nearby_" + peer.endpointId;
    let conv = state.conversations.find((c) => c.chatId === chatId);
    if (!conv) {
      conv = {
        chatId: chatId,
        title: peer.endpointName + " (Nearby)",
        username: "nearby_p2p",
        avatarInitials: initialsOf(peer.endpointName),
        avatarColor: "#00FF9D",
        isGroup: false,
        isOnline: true,
        lastSeenText: "Offline P2P_CLUSTER Connected",
        lastMessage: "Direct encrypted Nearby link active",
        lastMessageTime: Date.now(),
        unreadCount: 0
      };
      state.conversations.unshift(conv);
    }
    openChatRoom(chatId);
  }

  function renderChatMessages() {
    const container = document.getElementById("chatMessagesContainer");
    if (!container || !state.activeChatId) return;
    container.textContent = "";

    const messages = state.messagesByChat[state.activeChatId] || [];
    if (messages.length === 0) {
      const empty = document.createElement("div");
      empty.className = "empty-note";
      empty.textContent = "Say hello on ConnectX Messenger!";
      container.appendChild(empty);
      return;
    }

    messages.forEach((msg) => {
      const isMe = msg.senderId === "local_me";
      const bubble = document.createElement("div");
      bubble.className = "msg-bubble " + (isMe ? "me" : "them");

      if (msg.replyToText) {
        const q = document.createElement("div");
        q.className = "msg-reply-quote";
        q.textContent = "Replying to: " + msg.replyToText;
        bubble.appendChild(q);
      }

      const txt = document.createElement("div");
      txt.className = "msg-text";
      txt.textContent = msg.attachmentName && msg.text !== msg.attachmentName
        ? "[" + msg.attachmentName + "] " + msg.text
        : msg.text;
      bubble.appendChild(txt);

      const meta = document.createElement("div");
      meta.className = "msg-meta";

      const tick = msg.status === "read" ? " ✓✓" : msg.status === "delivered" ? " ✓✓" : msg.status === "sent" ? " ✓" : " • Queued";
      const timeSpan = document.createElement("span");
      timeSpan.textContent = formatTime(msg.timestamp) + (isMe ? tick : "");

      const actions = document.createElement("span");
      actions.className = "msg-actions";

      const replyBtn = document.createElement("button");
      replyBtn.className = "msg-mini-btn";
      replyBtn.type = "button";
      replyBtn.textContent = "Reply";
      replyBtn.addEventListener("click", () => {
        state.replyToText = msg.text;
        document.getElementById("replyBarText").textContent = "Replying: " + msg.text;
        document.getElementById("replyPreviewBar").classList.remove("hidden");
      });

      const delBtn = document.createElement("button");
      delBtn.className = "msg-mini-btn";
      delBtn.type = "button";
      delBtn.textContent = "Delete";
      delBtn.addEventListener("click", () => {
        callNative("deleteMessage", msg.messageId);
        state.messagesByChat[state.activeChatId] = messages.filter((m) => m.messageId !== msg.messageId);
        renderChatMessages();
      });

      actions.appendChild(replyBtn);
      actions.appendChild(delBtn);
      meta.appendChild(timeSpan);
      meta.appendChild(actions);
      bubble.appendChild(meta);
      container.appendChild(bubble);
    });
  }

  function sendCurrentMessage(attachmentName, attachmentUri, msgType) {
    if (!state.activeChatId) return;
    const input = document.getElementById("chatMessageInput");
    const text = (input.value || "").trim();
    if (!text && !attachmentName) return;

    let created = safeParse(
      callNative(
        "sendMessage",
        state.activeChatId,
        text,
        state.replyToText || "",
        msgType || "text",
        attachmentName || "",
        attachmentUri || ""
      ),
      null
    );

    if (!created || !created.messageId) {
      created = {
        messageId: "msg_" + Date.now(),
        chatId: state.activeChatId,
        senderId: "local_me",
        senderName: state.profile.displayName,
        text: text || attachmentName,
        replyToText: state.replyToText || "",
        attachmentName: attachmentName || "",
        status: "sent",
        timestamp: Date.now()
      };
    }

    callNative("vibrate", 25);

    if (!state.messagesByChat[state.activeChatId]) {
      state.messagesByChat[state.activeChatId] = [];
    }
    state.messagesByChat[state.activeChatId].push(created);

    const conv = state.conversations.find((c) => c.chatId === state.activeChatId);
    if (conv) {
      conv.lastMessage = created.text;
      conv.lastMessageTime = created.timestamp;
    }

    input.value = "";
    state.replyToText = "";
    document.getElementById("replyPreviewBar").classList.add("hidden");
    renderChatMessages();
    renderConversations();
  }

  function performFriendAction(friendId, action) {
    callNative("friendAction", friendId, action);
    if (action === "reject" || action === "remove") {
      state.friends = state.friends.filter((f) => f.friendId !== friendId);
    } else if (action === "accept" || action === "unblock") {
      const f = state.friends.find((x) => x.friendId === friendId);
      if (f) f.relationship = "friend";
    } else if (action === "block" || action === "report") {
      const f = state.friends.find((x) => x.friendId === friendId);
      if (f) f.relationship = "blocked";
    }
    renderFriends();
    renderActiveFriendsStrip();
  }

  function toggleTheme() {
    state.theme = state.theme === "dark" ? "light" : "dark";
    applyTheme();
    renderDeviceSpecs();
    callNative("setTheme", state.theme);
  }

  function bootstrapFromNative() {
    const raw = callNative("getBootstrapData");
    const data = safeParse(raw, null);
    if (data && data.deviceInfo) {
      state.deviceInfo = data.deviceInfo || state.deviceInfo;
      state.nearbyCapabilities = data.nearbyCapabilities || state.nearbyCapabilities;
      state.nearbyState = data.nearbyState || state.nearbyState;
      if (data.profile && data.profile.uid) state.profile = data.profile;
      if (Array.isArray(data.conversations) && data.conversations.length > 0) {
        state.conversations = data.conversations;
      }
      if (Array.isArray(data.friends) && data.friends.length > 0) {
        state.friends = data.friends;
      }
      state.lang = data.language === "bn" ? "bn" : "en";
      state.theme = data.theme === "light" ? "light" : "dark";
    }
    renderAll();
  }

  function renderAll() {
    applyTheme();
    applyTranslations();
    renderProfileBannerAndTab();
    renderActiveFriendsStrip();
    renderConversations();
    renderFriends();
    renderNearby();
    renderDeviceSpecs();
  }

  window.ConnectXNativeDispatch = function (eventName, payload) {
    if (eventName === "networkChanged" && payload) {
      state.deviceInfo.online = Boolean(payload.online);
      state.deviceInfo.transport = payload.transport || "none";
      renderNetworkBadge();
      renderDeviceSpecs();
    } else if (eventName === "permissionsUpdated" && payload) {
      state.deviceInfo.permissions = payload;
      if (state.nearbyCapabilities) {
        state.nearbyCapabilities.nearbyPermissionGranted = Boolean(payload.nearby);
      }
      renderPermissions();
      renderNearby();
    } else if (eventName === "nearbyStateChanged" && payload) {
      state.nearbyState = payload;
      renderNearby();
    } else if (eventName === "nearbyMessageReceived" && payload) {
      state.nearbyLogs.push(payload);
      const chatId = "nearby_" + payload.endpointId;
      if (!state.messagesByChat[chatId]) state.messagesByChat[chatId] = [];
      state.messagesByChat[chatId].push({
        messageId: "n_" + payload.timestamp,
        chatId: chatId,
        senderId: payload.endpointId,
        senderName: payload.senderName,
        text: payload.text,
        status: "delivered",
        timestamp: payload.timestamp
      });
      renderNearby();
      if (state.activeChatId === chatId) renderChatMessages();
    } else if ((eventName === "mediaSelected" || eventName === "documentSelected") && payload) {
      if (state.activeChatId) {
        sendCurrentMessage(payload.name, payload.uri, eventName === "mediaSelected" ? "image" : "document");
      } else {
        callNative("showNativeToast", "Attached: " + payload.name);
      }
    } else if (eventName === "languageChanged" && payload) {
      state.lang = payload.language === "bn" ? "bn" : "en";
      applyTranslations();
      renderDeviceSpecs();
    } else if (eventName === "themeChanged" && payload) {
      state.theme = payload.theme === "light" ? "light" : "dark";
      applyTheme();
      renderDeviceSpecs();
    } else if (eventName === "nativeReady" && payload) {
      state.deviceInfo.online = Boolean(payload.online);
      state.deviceInfo.transport = payload.transport || "none";
      renderNetworkBadge();
    }
  };

  function bindEvents() {
    document.querySelectorAll(".nav-item").forEach((btn) => {
      btn.addEventListener("click", () => switchTab(btn.getAttribute("data-tab")));
    });

    document.getElementById("themeToggleBtn").addEventListener("click", toggleTheme);
    document.getElementById("profileThemeBtn").addEventListener("click", toggleTheme);
    document.getElementById("homeProfileBtn").addEventListener("click", () => switchTab("nearby"));
    document.getElementById("notifQuickBtn").addEventListener("click", () => callNative("requestPermissions", "NOTIFICATIONS"));
    document.getElementById("seeAllChatsBtn").addEventListener("click", () => switchTab("chats"));
    document.getElementById("quickNearbyBtn").addEventListener("click", () => switchTab("nearby"));
    document.getElementById("quickNewGroupBtn").addEventListener("click", () => {
      switchTab("chats");
      state.chatFilter = "groups";
      document.querySelectorAll("[data-chat-filter]").forEach((b) => {
        b.classList.toggle("active", b.getAttribute("data-chat-filter") === "groups");
      });
      document.getElementById("createGroupPanel").classList.remove("hidden");
      renderConversations();
    });

    const toggleLang = () => {
      state.lang = state.lang === "en" ? "bn" : "en";
      applyTranslations();
      renderFriends();
      renderNearby();
      renderDeviceSpecs();
      callNative("setLanguage", state.lang);
    };
    document.getElementById("langToggleBtn").addEventListener("click", toggleLang);
    document.getElementById("profileLangBtn").addEventListener("click", toggleLang);

    document.getElementById("homeSearchInput").addEventListener("input", (e) => {
      state.homeSearch = e.target.value || "";
      renderConversations();
    });
    document.getElementById("chatsSearchInput").addEventListener("input", (e) => {
      state.chatsSearch = e.target.value || "";
      renderConversations();
    });
    document.getElementById("friendsSearchInput").addEventListener("input", (e) => {
      state.friendsSearch = e.target.value || "";
      renderFriends();
    });

    document.querySelectorAll("[data-chat-filter]").forEach((btn) => {
      btn.addEventListener("click", () => {
        state.chatFilter = btn.getAttribute("data-chat-filter");
        document.querySelectorAll("[data-chat-filter]").forEach((b) => b.classList.remove("active"));
        btn.classList.add("active");
        renderConversations();
      });
    });

    document.querySelectorAll("[data-friend-filter]").forEach((btn) => {
      btn.addEventListener("click", () => {
        state.friendFilter = btn.getAttribute("data-friend-filter");
        document.querySelectorAll("[data-friend-filter]").forEach((b) => b.classList.remove("active"));
        btn.classList.add("active");
        renderFriends();
      });
    });

    document.getElementById("chatsCreateGroupBtn").addEventListener("click", () => {
      document.getElementById("createGroupPanel").classList.toggle("hidden");
    });
    document.getElementById("closeGroupPanelBtn").addEventListener("click", () => {
      document.getElementById("createGroupPanel").classList.add("hidden");
    });
    document.getElementById("submitNewGroupBtn").addEventListener("click", () => {
      const input = document.getElementById("newGroupNameInput");
      const title = (input.value || "").trim();
      if (!title) return;
      const memberCount = state.selectedGroupMembers.size + 1;
      const conv = safeParse(callNative("createGroup", title, memberCount), null) || {
        chatId: "grp_" + Date.now(),
        title: title,
        username: "group_chat",
        avatarInitials: initialsOf(title),
        avatarColor: "#00B8FF",
        isGroup: true,
        isOnline: true,
        lastSeenText: memberCount + " members • Admin: You",
        lastMessage: "Group created on ConnectX",
        lastMessageTime: Date.now(),
        unreadCount: 0
      };
      state.conversations.unshift(conv);
      input.value = "";
      document.getElementById("createGroupPanel").classList.add("hidden");
      renderConversations();
    });

    document.getElementById("addFriendSubmitBtn").addEventListener("click", () => {
      const nameEl = document.getElementById("addFriendNameInput");
      const userEl = document.getElementById("addFriendUserInput");
      const idEl = document.getElementById("addFriendIdInput");
      const name = (nameEl.value || "").trim();
      const user = (userEl.value || "").trim().replace(/^@/, "");
      const cxId = (idEl.value || "").trim();
      if (!name || !user) return;
      const created = safeParse(callNative("addFriend", name, user, cxId), null) || {
        friendId: "usr_" + Date.now(),
        displayName: name,
        username: user,
        connectxId: cxId || "CX-2048-BD",
        avatarInitials: initialsOf(name),
        avatarColor: "#00B8FF",
        isOnline: true,
        lastSeenText: "Active now",
        relationship: "friend"
      };
      state.friends.unshift(created);
      nameEl.value = "";
      userEl.value = "";
      idEl.value = "";
      renderFriends();
      renderActiveFriendsStrip();
    });

    document.getElementById("saveProfileBtn").addEventListener("click", () => {
      const d = document.getElementById("editDisplayName").value;
      const u = document.getElementById("editUsername").value;
      const b = document.getElementById("editBio").value;
      const s = document.getElementById("editStatus").value;
      const updated = safeParse(callNative("updateProfile", d, u, b, s), null);
      if (updated && updated.uid) {
        state.profile = updated;
      } else {
        state.profile.displayName = d.trim() || state.profile.displayName;
        state.profile.username = u.trim() || state.profile.username;
        state.profile.bio = b.trim();
        state.profile.statusText = s.trim();
      }
      callNative("showNativeToast", state.lang === "bn" ? "প্রোফাইল সংরক্ষিত হয়েছে" : "Profile saved");
      renderProfileBannerAndTab();
    });

    document.querySelectorAll("[data-perm]").forEach((btn) => {
      btn.addEventListener("click", () => callNative("requestPermissions", btn.getAttribute("data-perm")));
    });

    document.getElementById("btnRequestNearbyPerm").addEventListener("click", () => callNative("requestPermissions", "NEARBY"));
    document.getElementById("btnStartScan").addEventListener("click", () => callNative("startNearbyScan"));
    document.getElementById("btnStopScan").addEventListener("click", () => callNative("stopNearbyScan"));
    document.getElementById("btnToggleAdvertise").addEventListener("click", () => {
      if (state.nearbyState.isAdvertising) {
        callNative("stopNearbyAdvertise");
      } else {
        callNative("startNearbyAdvertise");
      }
    });

    document.getElementById("nearbyBroadcastSendBtn").addEventListener("click", () => {
      const input = document.getElementById("nearbyBroadcastInput");
      const text = (input.value || "").trim();
      if (!text) return;
      const sentCount = callNative("broadcastNearbyMessage", text) || 0;
      state.nearbyLogs.push({
        senderName: state.profile.displayName + " (→ " + sentCount + " peers)",
        text: text,
        timestamp: Date.now()
      });
      input.value = "";
      renderNearby();
    });

    document.getElementById("chatBackBtn").addEventListener("click", () => switchTab(state.activeTab || "home"));
    document.getElementById("cancelReplyBtn").addEventListener("click", () => {
      state.replyToText = "";
      document.getElementById("replyPreviewBar").classList.add("hidden");
    });
    document.getElementById("chatSendBtn").addEventListener("click", () => sendCurrentMessage());
    document.getElementById("chatMessageInput").addEventListener("keydown", (e) => {
      if (e.key === "Enter") {
        e.preventDefault();
        sendCurrentMessage();
      }
    });
    document.getElementById("chatPhotoBtn").addEventListener("click", () => callNative("openPhotoPicker", "all"));
    document.getElementById("chatDocBtn").addEventListener("click", () => callNative("openDocumentPicker"));
    document.getElementById("chatMicBtn").addEventListener("click", () => callNative("requestPermissions", "MICROPHONE"));

    document.querySelectorAll("#emojiStrip .emoji-btn").forEach((btn) => {
      btn.addEventListener("click", () => {
        const input = document.getElementById("chatMessageInput");
        input.value = (input.value || "") + btn.textContent;
        input.focus();
      });
    });
  }

  document.addEventListener("DOMContentLoaded", () => {
    bindEvents();
    renderAll();
    bootstrapFromNative();
  });
})();

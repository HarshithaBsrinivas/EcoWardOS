import axios from 'axios';
import {
  AuthResponse,
  User,
  TreeSummary,
  TreeDetail,
  TreeScan,
  CitizenReport,
  TreeAdoption,
  InterventionCase,
  RecoveryVerification,
  UserScoreSummary,
  LeaderboardEntry,
  AnalyticsOverview
} from '../types';

const API_BASE = import.meta.env.VITE_API_URL || 'http://localhost:8080';

export const apiClient = axios.create({
  baseURL: API_BASE,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request interceptor to attach JWT
apiClient.interceptors.request.use((config) => {
  const token = localStorage.getItem('ecowardos_token');
  if (token && config.headers) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Response interceptor to gracefully handle 401s
apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response && error.response.status === 401) {
      // Clear token on unauthorized session expiration if on protected routes
      localStorage.removeItem('ecowardos_token');
      localStorage.removeItem('ecowardos_user');
    }
    return Promise.reject(error);
  }
);

// Auth API
export const authApi = {
  login: async (email: string, pass: string): Promise<AuthResponse> => {
    const res = await apiClient.post<AuthResponse>('/api/auth/login', { email, password: pass });
    return res.data;
  },
  register: async (data: { email: string; password: string; fullName: string; role?: string; phone?: string; organization?: string }): Promise<AuthResponse> => {
    const res = await apiClient.post<AuthResponse>('/api/auth/register', data);
    return res.data;
  },
  getMe: async (): Promise<User> => {
    const res = await apiClient.get<User>('/api/auth/me');
    return res.data;
  },
};

// Tree Registry & Spatial API
export const treeApi = {
  getTrees: async (params?: { wardId?: string; healthStatus?: string; severity?: string; query?: string }): Promise<TreeSummary[]> => {
    const res = await apiClient.get<TreeSummary[]>('/api/trees', { params });
    return res.data;
  },
  getNearbyTrees: async (lat: number, lng: number, radiusKm: number = 2.0): Promise<TreeSummary[]> => {
    const res = await apiClient.get<TreeSummary[]>('/api/trees/nearby', {
      params: { lat, lng, radiusKm },
    });
    return res.data;
  },
  getTreeDetail: async (id: string): Promise<TreeDetail> => {
    const res = await apiClient.get<TreeDetail>(`/api/trees/${id}`);
    return res.data;
  },
  createTree: async (data: { species: string; commonName?: string; locationDescription?: string; latitude: number; longitude: number; wardId?: string; imageUrl?: string }): Promise<TreeSummary> => {
    const res = await apiClient.post<TreeSummary>('/api/trees', data);
    return res.data;
  },
};

// Scanning & AI Inference API
export const scanApi = {
  analyzeTree: async (formData: FormData): Promise<TreeScan> => {
    const res = await apiClient.post<TreeScan>('/api/scans/analyze', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
    return res.data;
  },
};

// Citizen Reports API
export const reportApi = {
  submitReport: async (data: { treeId: string; category: string; description: string; imageUrl?: string; latitude?: number; longitude?: number; severity?: string }): Promise<CitizenReport> => {
    const res = await apiClient.post<CitizenReport>('/api/reports', data);
    return res.data;
  },
  getMyReports: async (): Promise<CitizenReport[]> => {
    const res = await apiClient.get<CitizenReport[]>('/api/reports/my-reports');
    return res.data;
  },
  getTreeReports: async (treeId: string): Promise<CitizenReport[]> => {
    const res = await apiClient.get<CitizenReport[]>(`/api/reports/tree/${treeId}`);
    return res.data;
  },
};

// Tree Adoption API
export const adoptionApi = {
  adoptTree: async (treeId: string, notes?: string): Promise<TreeAdoption> => {
    const res = await apiClient.post<TreeAdoption>('/api/adoptions', { treeId, notes });
    return res.data;
  },
  getMyAdoptions: async (): Promise<TreeAdoption[]> => {
    const res = await apiClient.get<TreeAdoption[]>('/api/adoptions/my-adoptions');
    return res.data;
  },
  relinquishAdoption: async (treeId: string): Promise<void> => {
    await apiClient.delete(`/api/adoptions/${treeId}/relinquish`);
  },
};

// Municipal Intervention API
export const interventionApi = {
  getQueue: async (params?: { wardId?: string; status?: string }): Promise<InterventionCase[]> => {
    const res = await apiClient.get<InterventionCase[]>('/api/interventions/queue', { params });
    return res.data;
  },
  getById: async (id: string): Promise<InterventionCase> => {
    const res = await apiClient.get<InterventionCase>(`/api/interventions/${id}`);
    return res.data;
  },
  assign: async (id: string, data: { assignedToUserId?: string; interventionType?: string; actionNotes?: string }): Promise<InterventionCase> => {
    const res = await apiClient.post<InterventionCase>(`/api/interventions/${id}/assign`, data);
    return res.data;
  },
  updateStatus: async (id: string, data: { status: string; actionNotes?: string; afterImageUrl?: string }): Promise<InterventionCase> => {
    const res = await apiClient.patch<InterventionCase>(`/api/interventions/${id}/status`, data);
    return res.data;
  },
};

// Recovery Verification API
export const recoveryApi = {
  submitVerification: async (data: { interventionCaseId: string; verificationImageUrl: string; outcome: string; assessedHealthStatus?: string; notes?: string }): Promise<RecoveryVerification> => {
    const res = await apiClient.post<RecoveryVerification>('/api/recovery/verify', data);
    return res.data;
  },
  getTreeVerifications: async (treeId: string): Promise<RecoveryVerification[]> => {
    const res = await apiClient.get<RecoveryVerification[]>(`/api/recovery/tree/${treeId}`);
    return res.data;
  },
};

// EcoScore API
export const ecoscoreApi = {
  getMyScore: async (): Promise<UserScoreSummary> => {
    const res = await apiClient.get<UserScoreSummary>('/api/ecoscore/my-score');
    return res.data;
  },
  getLeaderboard: async (): Promise<LeaderboardEntry[]> => {
    const res = await apiClient.get<LeaderboardEntry[]>('/api/ecoscore/leaderboard');
    return res.data;
  },
};

// Municipal Analytics API
export const analyticsApi = {
  getOverview: async (): Promise<AnalyticsOverview> => {
    const res = await apiClient.get<AnalyticsOverview>('/api/analytics/overview');
    return res.data;
  },
};

export type Role = 'ROLE_CITIZEN' | 'ROLE_AUTHORITY' | 'ROLE_ADMIN';

export type HealthCondition = 'HEALTHY' | 'STRESSED_DRY' | 'POSSIBLY_DISEASED' | 'CRITICAL' | 'INSUFFICIENT_EVIDENCE';

export type SeverityLevel = 'NONE' | 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';

export type PriorityLevel = 'NORMAL' | 'MODERATE' | 'HIGH' | 'CRITICAL';

export type InterventionStatus = 
  | 'REPORTED'
  | 'TRIAGED'
  | 'ASSIGNED'
  | 'IN_PROGRESS'
  | 'ACTION_COMPLETED'
  | 'RECOVERY_MONITORING'
  | 'VERIFIED_RECOVERED'
  | 'CLOSED';

export type InterventionType = 
  | 'WATERING'
  | 'PRUNING'
  | 'PEST_TREATMENT'
  | 'SOIL_AERATION'
  | 'FERTILIZATION'
  | 'STRUCTURAL_SUPPORT'
  | 'OTHER';

export interface User {
  id: string;
  email: string;
  fullName: string;
  role: Role;
  ecoScore: number;
  phone?: string;
  organization?: string;
}

export interface AuthResponse {
  token: string;
  tokenType: string;
  user: User;
}

export interface TreeSummary {
  id: string;
  treeCode: string;
  species: string;
  commonName?: string;
  locationDescription?: string;
  latitude: number;
  longitude: number;
  wardId?: string;
  wardNumber?: string;
  wardName?: string;
  healthStatus: HealthCondition;
  severity: SeverityLevel;
  aiConfidence: number;
  priorityScore: number;
  priorityLevel: PriorityLevel;
  lifecycleStatus: string;
  imageUrl?: string;
  lastAssessedAt?: string;
}

export interface TreeDetail extends TreeSummary {
  priorityReasonsJson?: string;
  createdAt: string;
  isAdoptedByMe: boolean;
  totalScans: number;
  activeReports: number;
  recentScans: TreeScan[];
  recentReports: CitizenReport[];
  interventionHistory: InterventionCase[];
}

export interface TreeScan {
  id: string;
  treeId: string;
  treeCode: string;
  userId?: string;
  userFullName?: string;
  imageUrl: string;
  latitude?: number;
  longitude?: number;
  condition: HealthCondition;
  severity: SeverityLevel;
  confidence: number;
  indicatorsJson?: string;
  recommendation: string;
  explanation: string;
  modelVersion: string;
  assessmentType: string;
  scannedAt: string;
}

export interface CitizenReport {
  id: string;
  treeId: string;
  treeCode: string;
  userId?: string;
  userFullName?: string;
  category: string;
  description: string;
  imageUrl?: string;
  latitude?: number;
  longitude?: number;
  status: string;
  severity: string;
  createdAt: string;
  updatedAt: string;
}

export interface TreeAdoption {
  id: string;
  treeId: string;
  treeCode: string;
  species: string;
  healthStatus: HealthCondition;
  severity: SeverityLevel;
  imageUrl?: string;
  latitude?: number;
  longitude?: number;
  userId: string;
  userFullName?: string;
  adoptedAt: string;
  status: string;
  lastCaredAt?: string;
  notes?: string;
}

export interface InterventionCase {
  id: string;
  treeId: string;
  treeCode: string;
  species: string;
  healthStatus: HealthCondition;
  latitude: number;
  longitude: number;
  locationDescription?: string;
  wardId?: string;
  wardName?: string;
  assignedToUserId?: string;
  assignedToFullName?: string;
  priorityScore: number;
  status: InterventionStatus;
  interventionType: InterventionType;
  actionNotes?: string;
  beforeImageUrl?: string;
  afterImageUrl?: string;
  assignedAt?: string;
  completedAt?: string;
  verifiedAt?: string;
  createdAt: string;
  updatedAt: string;
}

export interface RecoveryVerification {
  id: string;
  interventionCaseId: string;
  treeId: string;
  treeCode: string;
  verifiedByUserId: string;
  verifiedByFullName: string;
  verificationImageUrl: string;
  outcome: 'RECOVERED' | 'NEEDS_FOLLOW_UP' | 'NOT_RECOVERED';
  assessedHealthStatus: HealthCondition;
  notes: string;
  verifiedAt: string;
}

export interface EcoScoreEvent {
  id: string;
  points: number;
  actionType: string;
  description: string;
  referenceId?: string;
  createdAt: string;
}

export interface Badge {
  id: string;
  title: string;
  description: string;
  icon: string;
  unlocked: boolean;
}

export interface UserScoreSummary {
  currentScore: number;
  rank: number;
  treesScanned: number;
  reportsSubmitted: number;
  treesAdopted: number;
  recentEvents: EcoScoreEvent[];
  badges: Badge[];
}

export interface LeaderboardEntry {
  userId: string;
  fullName: string;
  ecoScore: number;
  organization: string;
  treesScanned: number;
  reportsSubmitted: number;
  treesAdopted: number;
}

export interface WardHealthStat {
  wardId: string;
  wardNumber: string;
  wardName: string;
  totalTrees: number;
  healthyCount: number;
  stressedCount: number;
  diseasedCount: number;
  criticalCount: number;
  canopyHealthIndex: number;
}

export interface CategoryStat {
  category: string;
  count: number;
}

export interface PriorityHotspot {
  treeId: string;
  treeCode: string;
  species: string;
  wardName: string;
  latitude: number;
  longitude: number;
  priorityScore: number;
  priorityLevel: PriorityLevel;
  healthStatus: HealthCondition;
}

export interface AnalyticsOverview {
  totalTrees: number;
  healthyTrees: number;
  stressedTrees: number;
  diseasedTrees: number;
  criticalTrees: number;
  activeInterventions: number;
  completedInterventions: number;
  verifiedRecoveries: number;
  averageRecoveryRate: number;
  totalReports: number;
  totalScans: number;
  activeAdoptions: number;
  wardHealthStats: WardHealthStat[];
  reportCategoryStats: CategoryStat[];
  priorityHotspots: PriorityHotspot[];
}

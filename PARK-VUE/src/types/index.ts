export interface ParkingLot {
  id: number;
  name: string;
  address: string;
  longitude?: number;
  latitude?: number;
  totalSpaces: number;
  availableSpaces: number;
  enabled: 0 | 1; // Mapped from status/enabled
  rating: number;
  tags?: string[];
  imageUrl?: string;
  status: 0 | 1; // Keeping as requested
}

export interface User {
  id: number;
  username: string;
  nickname?: string;
  mobile?: string;
  balance: number;
  score: number;
  status: 0 | 1;
  createdAt: string;
}

export interface Order {
  id: number;
  orderNo: string;
  userId: number;
  lotId: number;
  vehiclePlate: string;
  startTime: string;
  endTime: string;
  status: 'PENDING' | 'PAID' | 'active' | 'completed' | 'cancelled' | 'timeout';
  totalAmount: number;
  payAmount: number;
  createTime: string;
}

export interface PricingRule {
  id: number;
  lotId: number;
  name: string;
  ruleType: 'hourly' | 'tiered' | 'flat';
  basePrice: number;
  unitPrice: number;
}

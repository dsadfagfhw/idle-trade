import request from './request'

export interface AiEstimate {
  price_range_low: number
  price_range_high: number
  suggested_price: number
  confidence: string
  condition_note: string
  reasoning: string[]
  comparable_references: string[]
}

export interface AiEstimateResult {
  status: string
  question?: string
  estimate?: AiEstimate
  report?: string
  error?: string
}

export function aiEstimate(data: Record<string, unknown>) {
  return request.post<unknown, AiEstimateResult>('/ai/estimate', data)
}

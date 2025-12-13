import request from '@/utils/request'
import type { ParkingLot } from '@/types'

export const getParkingLots = (params: any) => {
  return request({
    url: '/parking-lots',
    method: 'get',
    params
  })
}

export const getParkingLot = (id: number) => {
  return request({
    url: `/parking-lots/${id}`,
    method: 'get'
  })
}

export const createParkingLot = (data: Partial<ParkingLot>) => {
  return request({
    url: '/parking-lots',
    method: 'post',
    data
  })
}

export const updateParkingLot = (id: number, data: Partial<ParkingLot>) => {
  return request({
    url: `/parking-lots/${id}`,
    method: 'put',
    data
  })
}

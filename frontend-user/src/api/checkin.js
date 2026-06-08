import request from './request'

export function getCheckinStreak() {
  return request.get('/student/checkin/streak')
}

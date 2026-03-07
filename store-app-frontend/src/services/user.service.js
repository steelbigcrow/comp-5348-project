import http from '../http-common';

class UserDataService {
  update(_id, data) {
    return http.put('/store/me/info', data);
  }

  get(_id) {
    return http.get('/store/me/info');
  }

  login(data) {
    return http.post('/store/auth/login', data);
  }

  create(data) {
    return http.post('/store/auth/register', data);
  }

  logout() {
    return http.post('/store/auth/logout', {});
  }

}

export default new UserDataService();

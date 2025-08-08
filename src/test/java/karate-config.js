function fn() {
  var config = {
    springBaseUrl: java.lang.System.getProperty('spring.baseUrl', 'http://localhost:4000'),
    expressBaseUrl: java.lang.System.getProperty('express.baseUrl', 'http://localhost:4000')
  };
  return config;
}

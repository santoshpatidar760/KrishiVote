import { createSlice } from '@reduxjs/toolkit';

const initialState = {
  farmers: [],
  currentFarmer: null,
  loading: false,
  error: null,
  searchQuery: '',
  filters: {
    membershipStatus: [],
    verificationStatus: [],
    cropTypes: [],
  },
  pagination: {
    page: 0,
    size: 10,
    total: 0,
  },
};

const farmerSlice = createSlice({
  name: 'farmer',
  initialState,
  reducers: {
    setLoading: (state, action) => {
      state.loading = action.payload;
    },
    setError: (state, action) => {
      state.error = action.payload;
    },
    setFarmers: (state, action) => {
      state.farmers = action.payload;
    },
    addFarmer: (state, action) => {
      state.farmers.push(action.payload);
    },
    updateFarmer: (state, action) => {
      const index = state.farmers.findIndex(f => f.id === action.payload.id);
      if (index !== -1) {
        state.farmers[index] = action.payload;
      }
    },
    removeFarmer: (state, action) => {
      state.farmers = state.farmers.filter(f => f.id !== action.payload);
    },
    setCurrentFarmer: (state, action) => {
      state.currentFarmer = action.payload;
    },
    setSearchQuery: (state, action) => {
      state.searchQuery = action.payload;
    },
    setFilters: (state, action) => {
      state.filters = { ...state.filters, ...action.payload };
    },
    setPagination: (state, action) => {
      state.pagination = { ...state.pagination, ...action.payload };
    },
    clearFilters: (state) => {
      state.filters = initialState.filters;
      state.searchQuery = '';
    },
  },
});

export const {
  setLoading,
  setError,
  setFarmers,
  addFarmer,
  updateFarmer,
  removeFarmer,
  setCurrentFarmer,
  setSearchQuery,
  setFilters,
  setPagination,
  clearFilters,
} = farmerSlice.actions;

export default farmerSlice.reducer;

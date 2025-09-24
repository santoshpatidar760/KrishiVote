import { createSlice } from '@reduxjs/toolkit';

const initialState = {
  crops: [],
  currentCrop: null,
  loading: false,
  error: null,
  searchQuery: '',
  filters: {
    category: [],
    season: [],
    waterRequirement: [],
    soilType: [],
  },
  recommendations: [],
  marketTrends: [],
  pagination: {
    page: 0,
    size: 10,
    total: 0,
  },
};

const cropSlice = createSlice({
  name: 'crop',
  initialState,
  reducers: {
    setLoading: (state, action) => {
      state.loading = action.payload;
    },
    setError: (state, action) => {
      state.error = action.payload;
    },
    setCrops: (state, action) => {
      state.crops = action.payload;
    },
    addCrop: (state, action) => {
      state.crops.push(action.payload);
    },
    updateCrop: (state, action) => {
      const index = state.crops.findIndex(c => c.id === action.payload.id);
      if (index !== -1) {
        state.crops[index] = action.payload;
      }
    },
    removeCrop: (state, action) => {
      state.crops = state.crops.filter(c => c.id !== action.payload);
    },
    setCurrentCrop: (state, action) => {
      state.currentCrop = action.payload;
    },
    setSearchQuery: (state, action) => {
      state.searchQuery = action.payload;
    },
    setFilters: (state, action) => {
      state.filters = { ...state.filters, ...action.payload };
    },
    setRecommendations: (state, action) => {
      state.recommendations = action.payload;
    },
    setMarketTrends: (state, action) => {
      state.marketTrends = action.payload;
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
  setCrops,
  addCrop,
  updateCrop,
  removeCrop,
  setCurrentCrop,
  setSearchQuery,
  setFilters,
  setRecommendations,
  setMarketTrends,
  setPagination,
  clearFilters,
} = cropSlice.actions;

export default cropSlice.reducer;
